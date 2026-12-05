package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class Plan {

	private Long id;
	private String code;
	private String name;
	private int maxUsers;
	private BigDecimal monthlyPrice;
	private boolean active = true;
	private Instant createdAt;
	private Instant updatedAt;
}
