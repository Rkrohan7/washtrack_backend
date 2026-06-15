package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Bill;
import com.washtrack.app.service.BillingService;
import com.washtrack.app.common.enums.PaymentStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.PaymentDto;
import com.washtrack.app.dto.PaymentRequest;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;
    private final BillingService billingService;
    private final CurrentUser currentUser;
    private final StorageService storageService;

    public List<PaymentDto> list(Long billId, Long societyId) {
        AuthPrincipal me = currentUser.get();
        List<Payment> all;
        if (billId != null) {
            billingService.findAuthorized(billId);
            all = repository.findAllByBillId(billId);
        } else if (societyId != null) {
            all = repository.findAllBySocietyId(societyId);
        } else if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else {
            all = me.getSocietyIds() == null || me.getSocietyIds().isEmpty()
                    ? List.of()
                    : repository.findAllBySocietyIdIn(me.getSocietyIds());
        }
        return all.stream()
                .filter(p -> me.canAccessSociety(p.getSociety().getId()))
                .sorted(Comparator.comparing(Payment::getPaidAt).reversed())
                .map(PaymentDto::from)
                .toList();
    }

    public PaymentDto get(Long id) {
        return PaymentDto.from(findAuthorized(id));
    }

    @Transactional
    public PaymentDto create(PaymentRequest req) {
        Bill bill = billingService.findAuthorized(req.getBillId());
        int amount = req.getAmount();
        int discount = req.getDiscount() == null ? 0 : req.getDiscount();
        if (amount + discount > bill.getTotalAmount() + (bill.getAmountPaid() == null ? 0 : 0)) {
            // soft check: warn if heavily over-paid; allow it for now
        }
        if (amount < 0 || discount < 0) {
            throw new BadRequestException("Amount and discount must be non-negative");
        }

        Payment p = Payment.builder()
                .bill(bill)
                .customer(bill.getCustomer())
                .society(bill.getSociety())
                .amount(amount)
                .discount(discount)
                .method(req.getMethod())
                .reference(req.getReference())
                .gatewayPaymentId(req.getGatewayPaymentId())
                .screenshotUrl(req.getScreenshotUrl())
                .screenshotPath(req.getScreenshotPath())
                .status(req.getStatus() == null ? PaymentStatus.SUCCESS : req.getStatus())
                .recordedBy(String.valueOf(currentUser.id()))
                .paidAt(req.getPaidAt() == null ? Instant.now() : req.getPaidAt())
                .build();
        Payment saved = repository.save(p);

        if (saved.getStatus() == PaymentStatus.SUCCESS) {
            // amount paid against the bill = received + discount waived
            billingService.applyPaymentDelta(bill, amount + discount);
        }
        return PaymentDto.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Payment p = findAuthorized(id);
        if (p.getStatus() == PaymentStatus.SUCCESS) {
            billingService.applyPaymentDelta(p.getBill(),
                    -(p.getAmount() + (p.getDiscount() == null ? 0 : p.getDiscount())));
        }
        if (StringUtils.hasText(p.getScreenshotPath())) {
            storageService.delete(p.getScreenshotPath());
        }
        repository.delete(p);
    }

    public Payment findAuthorized(Long id) {
        Payment p = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessSociety(p.getSociety().getId())) {
            throw new ResourceNotFoundException("Payment", id.toString());
        }
        return p;
    }
}
