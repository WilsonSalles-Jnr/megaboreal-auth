package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Invitation {

	private UUID id;
	private UUID organizationId;
	private String email;
	private UUID roleId;
	private String tokenHash;
	private InvitationStatus status = InvitationStatus.PENDING;
	private Instant expiresAt;
	private UUID invitedBy;
	private Instant createdAt;
	private Instant acceptedAt;
	private Instant revokedAt;
}
