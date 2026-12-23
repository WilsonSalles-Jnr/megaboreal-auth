package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Organization {

	private UUID id;
	private UUID matrizId;
	private String legalName;
	private String displayName;
	private String taxId;
	private EntityStatus status = EntityStatus.ACTIVE;
	private Instant createdAt;
	private Instant updatedAt;
}
