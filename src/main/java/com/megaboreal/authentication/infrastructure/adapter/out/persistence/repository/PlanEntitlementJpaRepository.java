package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.PlanEntitlementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanEntitlementJpaRepository extends JpaRepository<PlanEntitlementEntity, UUID> {

	List<PlanEntitlementEntity> findByPlanVersionId(UUID planVersionId);
}
