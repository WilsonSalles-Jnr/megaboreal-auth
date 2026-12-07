package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class PlanVersion {

	private UUID id;
	private UUID planId;
	private String planCode;
	private int version;
	private PlanVersionStatus status = PlanVersionStatus.ACTIVE;
	private BigDecimal monthlyPrice;
	private Instant effectiveFrom;
	private Instant createdAt;
}
