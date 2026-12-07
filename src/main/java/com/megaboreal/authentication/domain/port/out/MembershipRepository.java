package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository {

	Optional<Membership> findById(UUID id);

	Optional<Membership> findByUserIdAndOrganizationId(UUID userId, UUID organizationId);

	Optional<Membership> findByUserIdAndOrganizationIdAndStatus(UUID userId, UUID organizationId,
			MembershipStatus status);

	List<Membership> findByUserIdAndStatus(UUID userId, MembershipStatus status);

	List<Membership> findByOrganizationId(UUID organizationId);

	long countByOrganizationIdAndStatus(UUID organizationId, MembershipStatus status);

	long countActiveOwners(UUID organizationId);

	Membership save(Membership membership);
}
