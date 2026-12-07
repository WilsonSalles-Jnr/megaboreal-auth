package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Invitation;

import java.util.UUID;

public interface InviteMemberUseCase {

	Invitation invite(UUID organizationId, String email, String roleCode);
}
