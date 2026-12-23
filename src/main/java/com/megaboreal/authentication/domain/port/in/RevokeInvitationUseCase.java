package com.megaboreal.authentication.domain.port.in;

import java.util.UUID;

public interface RevokeInvitationUseCase {

	void revoke(UUID invitationId);
}
