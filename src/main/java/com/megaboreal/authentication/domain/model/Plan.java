package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Plan {

	private UUID id;
	private String code;
	private String name;
	private boolean active = true;
	private Instant createdAt;
	private Instant updatedAt;
}
