package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.BillStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "bills",
        uniqueConstraints = @UniqueConstraint(name = "uk_bill_customer_month",
                columnNames = {"customer_id", "month"}),
        indexes = {
                @Index(name = "idx_bill_company", columnList = "company_id"),
                @Index(name = "idx_bill_society_month", columnList = "society_id,month"),
                @Index(name = "idx_bill_status", columnList = "status"),
                @Index(name = "idx_bill_due", columnList = "due_date")
        })
public class Bill extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "bill_number", length = 64)
    private String billNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @Column(nullable = false, length = 7)
    private String month;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BillItem> items = new ArrayList<>();

    @Column(name = "sub_total", nullable = false)
    private Integer subTotal;

    @Column(nullable = false)
    @Builder.Default
    private Integer adjustment = 0;

    @Column(name = "adjustment_note")
    private String adjustmentNote;

    @Column(name = "total_amount", nullable = false)
    private Integer totalAmount;

    @Column(name = "amount_paid", nullable = false)
    @Builder.Default
    private Integer amountPaid = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private BillStatus status;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @Column(name = "delivered_whatsapp", nullable = false)
    @Builder.Default
    private Boolean deliveredViaWhatsApp = false;
}
