package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Branch {

	private UUID id;
	private UUID organizationId;
	private UUID tenantId;
	private String name;
	private EntityStatus status = EntityStatus.ACTIVE;
	private Instant createdAt;
	private Instant updatedAt;
}
