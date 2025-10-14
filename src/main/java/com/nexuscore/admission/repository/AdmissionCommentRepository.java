package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AdmissionCommentRepository extends JpaRepository<AdmissionComment, UUID> {
}
