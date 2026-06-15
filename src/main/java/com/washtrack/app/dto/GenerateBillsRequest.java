package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class GenerateBillsRequest {

    @NotNull
    private Long societyId;

    @NotBlank
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "month must be YYYY-MM")
    private String month;

    // Days after month-end before the bill is due (default 7)
    private Integer dueInDays;
}
