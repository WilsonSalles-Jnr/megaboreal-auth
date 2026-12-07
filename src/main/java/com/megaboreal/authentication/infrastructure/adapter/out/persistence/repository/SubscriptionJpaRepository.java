package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.SubscriptionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionEntity, UUID> {

	Optional<SubscriptionEntity> findByOrganizationId(UUID organizationId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from SubscriptionEntity s where s.organization.id = :organizationId")
	Optional<SubscriptionEntity> findByOrganizationIdForUpdate(@Param("organizationId") UUID organizationId);
}
