package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Matriz {

	public static final String NAME_PATTERN = "^[a-z0-9]+(-[a-z0-9]+)*$";

	private UUID id;
	private String name;
	private EntityStatus status = EntityStatus.ACTIVE;
	private Instant createdAt;
	private Instant updatedAt;

	public static boolean isValidName(String name) {
		return name != null && name.matches(NAME_PATTERN);
	}
}
