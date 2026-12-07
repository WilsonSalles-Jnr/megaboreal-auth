package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class User {

	private UUID id;
	private UserStatus status = UserStatus.PENDING;
	private String displayName;
	private String email;
	private String phone;
	private Instant emailVerifiedAt;
	private Instant createdAt;
	private Instant updatedAt;
	private Instant deletedAt;
}
