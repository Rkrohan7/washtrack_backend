package com.washtrack.app.repository;

import com.washtrack.app.common.enums.KycOwnerType;
import com.washtrack.app.common.enums.VerificationStatus;
import com.washtrack.app.model.KycDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KycDocumentRepository extends JpaRepository<KycDocument, Long> {

    List<KycDocument> findAllByOwnerTypeAndOwnerId(KycOwnerType ownerType, Long ownerId);

    List<KycDocument> findAllByOwnerTypeAndOwnerIdAndVerificationStatus(
            KycOwnerType ownerType, Long ownerId, VerificationStatus verificationStatus);

    List<KycDocument> findAllByVerificationStatus(VerificationStatus verificationStatus);

    void deleteAllByOwnerTypeAndOwnerId(KycOwnerType ownerType, Long ownerId);
}
