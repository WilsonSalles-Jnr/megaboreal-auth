package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.PlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlanJpaRepository extends JpaRepository<PlanEntity, Long> {

	Optional<PlanEntity> findByCode(String code);
}
