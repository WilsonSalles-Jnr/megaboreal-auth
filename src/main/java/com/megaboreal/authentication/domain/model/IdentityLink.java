package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class IdentityLink {

	private UUID id;
	private UUID userId;
	private String issuer;
	private String subject;
	private Instant createdAt;
}
