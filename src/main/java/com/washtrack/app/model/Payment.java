package com.washtrack.app.model;

import com.washtrack.app.model.Bill;
import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.PaymentMethod;
import com.washtrack.app.common.enums.PaymentStatus;
import com.washtrack.app.model.Customer;
import com.washtrack.app.model.Society;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "payments",
        indexes = {
                @Index(name = "idx_payment_bill", columnList = "bill_id"),
                @Index(name = "idx_payment_customer", columnList = "customer_id"),
                @Index(name = "idx_payment_paid_at", columnList = "paid_at")
        })
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @Column(nullable = false)
    private Integer amount;

    @Column(nullable = false)
    @Builder.Default
    private Integer discount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentMethod method;

    @Column(name = "reference_no", length = 128)
    private String reference;

    @Column(name = "gateway_payment_id", length = 128)
    private String gatewayPaymentId;

    @Column(name = "screenshot_url")
    private String screenshotUrl;

    @Column(name = "screenshot_path")
    private String screenshotPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PaymentStatus status;

    @Column(name = "recorded_by", length = 64)
    private String recordedBy;

    @Column(name = "paid_at", nullable = false)
    private Instant paidAt;
}
