package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository {

	Optional<Invitation> findByTokenHash(String tokenHash);

	List<Invitation> findByOrganizationIdAndStatus(UUID organizationId, InvitationStatus status);

	long countByOrganizationIdAndStatusAndExpiresAtAfter(UUID organizationId, InvitationStatus status,
			Instant expiresAt);

	Invitation save(Invitation invitation);
}
