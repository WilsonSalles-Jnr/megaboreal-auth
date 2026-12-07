package com.megaboreal.authentication.domain.port.in;

import java.util.UUID;

public interface RevokeMembershipUseCase {

	void revoke(UUID organizationId, UUID membershipId);
}
