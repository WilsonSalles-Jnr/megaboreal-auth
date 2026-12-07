package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.UUID;

public record InvitationResponse(
		UUID id,
		String email,
		String status,
		Instant expiresAt) {

	public static InvitationResponse of(com.megaboreal.authentication.domain.model.Invitation invitation) {
		return new InvitationResponse(invitation.getId(), invitation.getEmail(),
				invitation.getStatus().name(), invitation.getExpiresAt());
	}
}
