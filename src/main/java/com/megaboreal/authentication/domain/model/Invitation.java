package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Invitation {

	private UUID id;
	private List<UUID> matrizIds = new ArrayList<>();
	private String email;
	private UUID roleId;
	private String roleCode;
	private String tokenHash;
	private InvitationStatus status = InvitationStatus.PENDING;
	private Instant expiresAt;
	private UUID invitedBy;
	private Instant createdAt;
	private Instant acceptedAt;
	private Instant revokedAt;
}
