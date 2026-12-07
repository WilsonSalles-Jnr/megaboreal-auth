package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Role {

	private UUID id;
	private String code;
	private String name;
	private String description;
	private Instant createdAt;
}
