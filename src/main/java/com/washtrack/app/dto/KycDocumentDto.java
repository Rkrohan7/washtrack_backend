package com.washtrack.app.dto;

import com.washtrack.app.common.enums.DocumentType;
import com.washtrack.app.common.enums.KycOwnerType;
import com.washtrack.app.common.enums.VerificationStatus;
import com.washtrack.app.model.KycDocument;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class KycDocumentDto {
    private Long id;
    private KycOwnerType ownerType;
    private Long ownerId;
    private DocumentType documentType;
    private String documentUrl;
    private String documentNumber;
    private VerificationStatus verificationStatus;
    private String verificationNote;
    private Long verifiedBy;
    private Instant verifiedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public static KycDocumentDto from(KycDocument d) {
        return KycDocumentDto.builder()
                .id(d.getId())
                .ownerType(d.getOwnerType())
                .ownerId(d.getOwnerId())
                .documentType(d.getDocumentType())
                .documentUrl(d.getDocumentUrl())
                .documentNumber(d.getDocumentNumber())
                .verificationStatus(d.getVerificationStatus())
                .verificationNote(d.getVerificationNote())
                .verifiedBy(d.getVerifiedBy())
                .verifiedAt(d.getVerifiedAt())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
