package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Bill;
import com.washtrack.app.common.enums.BillStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class BillDto {
    private Long id;
    private String billNumber;
    private Long customerId;
    private String customerName;
    private Long societyId;
    private String societyName;
    private String month;
    private List<BillItemDto> items;
    private Integer subTotal;
    private Integer adjustment;
    private String adjustmentNote;
    private Integer totalAmount;
    private Integer amountPaid;
    private BillStatus status;
    private LocalDate dueDate;
    private Instant generatedAt;
    private Boolean deliveredViaWhatsApp;
    private Instant createdAt;
    private Instant updatedAt;

    public static BillDto from(Bill b) {
        return BillDto.builder()
                .id(b.getId())
                .billNumber(b.getBillNumber())
                .customerId(b.getCustomer().getId())
                .customerName(b.getCustomer().getName())
                .societyId(b.getSociety().getId())
                .societyName(b.getSociety().getName())
                .month(b.getMonth())
                .items(b.getItems() == null ? List.of()
                        : b.getItems().stream().map(BillItemDto::from).toList())
                .subTotal(b.getSubTotal())
                .adjustment(b.getAdjustment())
                .adjustmentNote(b.getAdjustmentNote())
                .totalAmount(b.getTotalAmount())
                .amountPaid(b.getAmountPaid())
                .status(b.getStatus())
                .dueDate(b.getDueDate())
                .generatedAt(b.getGeneratedAt())
                .deliveredViaWhatsApp(b.getDeliveredViaWhatsApp())
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .build();
    }
}
