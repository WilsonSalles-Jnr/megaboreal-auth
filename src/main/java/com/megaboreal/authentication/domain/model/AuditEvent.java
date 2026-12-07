package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class AuditEvent {

	private UUID id;
	private String eventType;
	private UUID actorUserId;
	private UUID organizationId;
	private UUID tenantId;
	private String result;
	private String ip;
	private String userAgent;
	private String traceId;
	private String details;
	private Instant createdAt;
}
