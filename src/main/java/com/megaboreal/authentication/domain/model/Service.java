package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class Service {

	private Long id;
	private Company company;
	private String name;
	private String description;
	private BigDecimal price;
	private Integer durationMinutes;
	private boolean active = true;
	private Instant createdAt;
	private Instant updatedAt;
}
