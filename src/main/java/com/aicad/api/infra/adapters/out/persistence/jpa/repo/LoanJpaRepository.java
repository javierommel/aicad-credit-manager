package com.aicad.api.infra.adapters.out.persistence.jpa.repo;

import com.aicad.api.infra.adapters.out.persistence.jpa.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LoanJpaRepository extends JpaRepository<LoanEntity, UUID> {
}
