package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.PaymentMethod;
import com.washtrack.app.common.enums.PaymentStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class PaymentRequest {

    @NotNull
    private Long billId;

    @NotNull
    @Min(0)
    private Integer amount;

    @Min(0)
    private Integer discount;

    @NotNull
    private PaymentMethod method;

    private String reference;
    private String gatewayPaymentId;

    private String screenshotUrl;
    private String screenshotPath;

    private PaymentStatus status;

    private Instant paidAt;
}
