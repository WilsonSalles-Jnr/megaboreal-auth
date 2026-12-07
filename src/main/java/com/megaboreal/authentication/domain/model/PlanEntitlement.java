package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class PlanEntitlement {

	private UUID id;
	private UUID planVersionId;
	private String entitlementKey;
	private EntitlementValueType valueType;
	private String value;
	private Instant effectiveFrom;
	private Instant createdAt;
}
