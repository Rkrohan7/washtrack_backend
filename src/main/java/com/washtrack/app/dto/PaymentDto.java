package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.PaymentMethod;
import com.washtrack.app.common.enums.PaymentStatus;
import com.washtrack.app.model.Payment;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class PaymentDto {
    private Long id;
    private Long billId;
    private Long customerId;
    private String customerName;
    private Long societyId;
    private Integer amount;
    private Integer discount;
    private PaymentMethod method;
    private String reference;
    private String gatewayPaymentId;
    private String screenshotUrl;
    private String screenshotPath;
    private PaymentStatus status;
    private String recordedBy;
    private Instant paidAt;
    private Instant createdAt;

    public static PaymentDto from(Payment p) {
        return PaymentDto.builder()
                .id(p.getId())
                .billId(p.getBill().getId())
                .customerId(p.getCustomer().getId())
                .customerName(p.getCustomer().getName())
                .societyId(p.getSociety().getId())
                .amount(p.getAmount())
                .discount(p.getDiscount())
                .method(p.getMethod())
                .reference(p.getReference())
                .gatewayPaymentId(p.getGatewayPaymentId())
                .screenshotUrl(p.getScreenshotUrl())
                .screenshotPath(p.getScreenshotPath())
                .status(p.getStatus())
                .recordedBy(p.getRecordedBy())
                .paidAt(p.getPaidAt())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
