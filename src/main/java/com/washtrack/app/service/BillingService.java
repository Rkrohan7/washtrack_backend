package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.repository.AttendanceRepository;
import com.washtrack.app.dto.AdjustmentRequest;
import com.washtrack.app.dto.BillDto;
import com.washtrack.app.dto.GenerateBillsRequest;
import com.washtrack.app.common.enums.AttendanceStatus;
import com.washtrack.app.common.enums.BillStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.model.Customer;
import com.washtrack.app.repository.CustomerRepository;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.model.Society;
import com.washtrack.app.service.SocietyService;
import com.washtrack.app.model.Vehicle;
import com.washtrack.app.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillingService {

    private final BillRepository billRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final AttendanceRepository attendanceRepository;
    private final SocietyService societyService;
    private final CurrentUser currentUser;

    public List<BillDto> list(Long societyId, String month, Long customerId) {
        AuthPrincipal me = currentUser.get();
        List<Bill> all;
        if (customerId != null) {
            all = billRepository.findAllByCustomerId(customerId);
        } else if (societyId != null && month != null) {
            societyService.findAuthorized(societyId);
            all = billRepository.findAllBySocietyIdAndMonth(societyId, month);
        } else if (societyId != null) {
            societyService.findAuthorized(societyId);
            all = billRepository.findAllBySocietyId(societyId);
        } else if (me.isSuperAdmin()) {
            all = billRepository.findAll();
        } else {
            all = me.getSocietyIds() == null || me.getSocietyIds().isEmpty()
                    ? List.of()
                    : billRepository.findAllBySocietyIdIn(me.getSocietyIds());
        }
        return all.stream()
                .filter(b -> me.canAccessSociety(b.getSociety().getId()))
                .sorted(Comparator.comparing(Bill::getMonth).reversed()
                        .thenComparing(b -> b.getCustomer().getName()))
                .map(BillDto::from)
                .toList();
    }

    public BillDto get(Long id) {
        return BillDto.from(findAuthorized(id));
    }

    @Transactional
    public List<BillDto> generate(GenerateBillsRequest req) {
        Society society = societyService.findAuthorized(req.getSocietyId());
        YearMonth ym;
        try {
            ym = YearMonth.parse(req.getMonth(), DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (Exception e) {
            throw new BadRequestException("Invalid month: " + req.getMonth());
        }

        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        int dueInDays = req.getDueInDays() == null ? 7 : req.getDueInDays();
        LocalDate dueDate = end.plusDays(dueInDays);

        List<Customer> customers = customerRepository.findAllBySocietyId(society.getId());
        List<BillDto> generated = new ArrayList<>();

        for (Customer customer : customers) {
            Bill existing = billRepository.findByCustomerIdAndMonth(customer.getId(), req.getMonth())
                    .orElse(null);

            List<Vehicle> vehicles = vehicleRepository.findAllByCustomerId(customer.getId());
            if (vehicles.isEmpty()) continue;

            int subTotal = 0;
            List<BillItem> items = new ArrayList<>();
            for (Vehicle v : vehicles) {
                long present = attendanceRepository.countByVehicleIdAndStatusAndDateBetween(
                        v.getId(), AttendanceStatus.PRESENT, start, end);
                int washes = (int) present;
                int rate = society.getRatePerWash();
                int amount = washes * rate;

                BillItem item = BillItem.builder()
                        .vehicle(v)
                        .regNumber(v.getRegNumber())
                        .washCount(washes)
                        .rate(rate)
                        .amount(amount)
                        .build();
                items.add(item);
                subTotal += amount;
            }

            Bill bill = existing != null ? existing : Bill.builder()
                    .customer(customer)
                    .society(society)
                    .month(req.getMonth())
                    .amountPaid(0)
                    .adjustment(0)
                    .deliveredViaWhatsApp(false)
                    .build();

            // Replace items
            if (existing != null) {
                bill.getItems().clear();
            } else {
                bill.setGeneratedAt(Instant.now());
                bill.setBillNumber(buildBillNumber(society, req.getMonth(), customer.getId()));
            }
            items.forEach(i -> i.setBill(bill));
            bill.getItems().addAll(items);

            int adj = bill.getAdjustment() == null ? 0 : bill.getAdjustment();
            bill.setSubTotal(subTotal);
            bill.setTotalAmount(subTotal + adj);
            bill.setDueDate(dueDate);
            bill.setStatus(deriveStatus(bill.getTotalAmount(), bill.getAmountPaid(), dueDate));

            generated.add(BillDto.from(billRepository.save(bill)));
        }
        log.info("Generated/refreshed {} bills for society {} month {}",
                generated.size(), society.getCode(), req.getMonth());
        return generated;
    }

    @Transactional
    public BillDto adjust(Long id, AdjustmentRequest req) {
        Bill bill = findAuthorized(id);
        bill.setAdjustment(req.getAdjustment());
        bill.setAdjustmentNote(req.getAdjustmentNote());
        bill.setTotalAmount(bill.getSubTotal() + bill.getAdjustment());
        bill.setStatus(deriveStatus(bill.getTotalAmount(), bill.getAmountPaid(), bill.getDueDate()));
        return BillDto.from(billRepository.save(bill));
    }

    @Transactional
    public BillDto markDelivered(Long id) {
        Bill bill = findAuthorized(id);
        bill.setDeliveredViaWhatsApp(true);
        return BillDto.from(billRepository.save(bill));
    }

    @Transactional
    public void delete(Long id) {
        Bill bill = findAuthorized(id);
        billRepository.delete(bill);
    }

    public Bill findAuthorized(Long id) {
        Bill b = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessSociety(b.getSociety().getId())) {
            throw new ResourceNotFoundException("Bill", id.toString());
        }
        return b;
    }

    /** Recompute the bill status & amount-paid based on payments. Called by PaymentService. */
    @Transactional
    public Bill applyPaymentDelta(Bill bill, int delta) {
        int paid = (bill.getAmountPaid() == null ? 0 : bill.getAmountPaid()) + delta;
        if (paid < 0) paid = 0;
        bill.setAmountPaid(paid);
        bill.setStatus(deriveStatus(bill.getTotalAmount(), paid, bill.getDueDate()));
        return billRepository.save(bill);
    }

    private BillStatus deriveStatus(int total, int paid, LocalDate dueDate) {
        if (paid >= total && total > 0) return BillStatus.PAID;
        if (paid > 0 && paid < total) return BillStatus.PARTIAL;
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) return BillStatus.OVERDUE;
        return BillStatus.UNPAID;
    }

    private String buildBillNumber(Society society, String month, Long customerId) {
        // e.g. WT-SKY-202605-12
        return "WT-" + society.getCode() + "-" + month.replace("-", "") + "-" + customerId;
    }
}
