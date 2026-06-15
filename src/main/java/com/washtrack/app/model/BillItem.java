package com.washtrack.app.model;

import com.washtrack.app.model.Vehicle;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "bill_items",
        indexes = @Index(name = "idx_billitem_bill", columnList = "bill_id"))
public class BillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "reg_number", nullable = false, length = 32)
    private String regNumber;

    @Column(name = "wash_count", nullable = false)
    private Integer washCount;

    @Column(nullable = false)
    private Integer rate;

    @Column(nullable = false)
    private Integer amount;
}
