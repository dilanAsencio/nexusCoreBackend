package com.nexuscore.common.repository;

import com.nexuscore.common.model.PaymentPurposeDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PaymentPurposeDictRepository extends JpaRepository<PaymentPurposeDict, UUID> {
}
