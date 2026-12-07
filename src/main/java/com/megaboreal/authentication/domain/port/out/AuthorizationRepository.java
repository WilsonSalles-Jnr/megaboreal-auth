package com.megaboreal.authentication.domain.port.out;

import java.util.Set;
import java.util.UUID;

public interface AuthorizationRepository {

	Set<String> findPermissionCodes(UUID membershipId);
}
