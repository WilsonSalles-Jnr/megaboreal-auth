package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Subscription {

	private UUID id;
	private UUID organizationId;
	private UUID planVersionId;
	private SubscriptionStatus status = SubscriptionStatus.TRIAL;
	private Instant currentPeriodStart;
	private Instant currentPeriodEnd;
	private Instant gracePeriodUntil;
	private String billingCustomerRef;
	private String billingSubscriptionRef;
	private Instant createdAt;
	private Instant updatedAt;
}
