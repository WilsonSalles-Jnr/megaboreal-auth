package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InvitationResponse(
		UUID id,
		String email,
		String status,
		String roleCode,
		List<UUID> matrizIds,
		Instant expiresAt,
		Instant createdAt) {

	public static InvitationResponse of(com.megaboreal.authentication.domain.model.Invitation invitation) {
		return new InvitationResponse(invitation.getId(), invitation.getEmail(),
				invitation.getStatus().name(), invitation.getRoleCode(), invitation.getMatrizIds(),
				invitation.getExpiresAt(), invitation.getCreatedAt());
	}
}
