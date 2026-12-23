package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository {

	Optional<Invitation> findById(UUID id);

	Optional<Invitation> findByTokenHash(String tokenHash);

	List<Invitation> findByMatrizIds(Collection<UUID> matrizIds);

	long countByMatrizIdAndStatusAndExpiresAtAfter(UUID matrizId, InvitationStatus status,
			Instant expiresAt);

	Invitation save(Invitation invitation);
}
