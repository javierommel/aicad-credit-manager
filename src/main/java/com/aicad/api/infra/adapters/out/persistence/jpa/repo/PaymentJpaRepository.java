package com.aicad.api.infra.adapters.out.persistence.jpa.repo;

import com.aicad.api.infra.adapters.out.persistence.jpa.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, UUID> {

    Optional<PaymentEntity> findByLoanIdAndReference(UUID loanId, String reference);
}
