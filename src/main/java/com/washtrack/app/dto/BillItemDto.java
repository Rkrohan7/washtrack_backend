package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.model.BillItem;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillItemDto {
    private Long id;
    private Long vehicleId;
    private String regNumber;
    private Integer washCount;
    private Integer rate;
    private Integer amount;

    public static BillItemDto from(BillItem i) {
        return BillItemDto.builder()
                .id(i.getId())
                .vehicleId(i.getVehicle().getId())
                .regNumber(i.getRegNumber())
                .washCount(i.getWashCount())
                .rate(i.getRate())
                .amount(i.getAmount())
                .build();
    }
}
