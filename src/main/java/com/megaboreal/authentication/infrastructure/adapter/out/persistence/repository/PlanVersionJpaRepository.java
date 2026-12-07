package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.domain.model.PlanVersionStatus;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.PlanVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlanVersionJpaRepository extends JpaRepository<PlanVersionEntity, UUID> {

	Optional<PlanVersionEntity> findByPlan_CodeAndStatus(String planCode, PlanVersionStatus status);
}
