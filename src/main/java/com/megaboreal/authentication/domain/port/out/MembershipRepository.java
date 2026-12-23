package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository {

	Optional<Membership> findById(UUID id);

	Optional<Membership> findByUserIdAndMatrizId(UUID userId, UUID matrizId);

	Optional<Membership> findByUserIdAndMatrizIdAndStatus(UUID userId, UUID matrizId,
			MembershipStatus status);

	List<Membership> findByUserIdAndStatus(UUID userId, MembershipStatus status);

	List<Membership> findByMatrizId(UUID matrizId);

	long countByMatrizIdAndStatus(UUID matrizId, MembershipStatus status);

	long countActiveOwners(UUID matrizId);

	Membership save(Membership membership);
}
