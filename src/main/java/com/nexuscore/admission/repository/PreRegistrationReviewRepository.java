package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.PreRegistrationReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PreRegistrationReviewRepository extends JpaRepository<PreRegistrationReview, UUID> {
}
