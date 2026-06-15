package com.washtrack.app.dto;

import com.washtrack.app.common.enums.DocumentType;
import com.washtrack.app.common.enums.KycOwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KycDocumentRequest {

    @NotNull
    private KycOwnerType ownerType;

    @NotNull
    private Long ownerId;

    @NotNull
    private DocumentType documentType;

    @NotBlank
    private String documentUrl;

    private String documentPath;

    private String documentNumber;
}
