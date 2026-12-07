package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.InvitationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationJpaRepository extends JpaRepository<InvitationEntity, UUID> {

	Optional<InvitationEntity> findByTokenHash(String tokenHash);

	List<InvitationEntity> findByOrganizationIdAndStatus(UUID organizationId, InvitationStatus status);

	long countByOrganizationIdAndStatusAndExpiresAtAfter(UUID organizationId, InvitationStatus status,
			Instant expiresAt);
}
