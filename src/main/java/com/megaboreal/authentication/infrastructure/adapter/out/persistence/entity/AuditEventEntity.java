package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "audit_events", schema = "authentication")
public class AuditEventEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "event_type", nullable = false, length = 100)
	private String eventType;

	@Column(name = "actor_user_id")
	private UUID actorUserId;

	@Column(name = "organization_id")
	private UUID organizationId;

	@Column(name = "tenant_id")
	private UUID tenantId;

	@Column(nullable = false, length = 20)
	private String result;

	@Column(length = 45)
	private String ip;

	@Column(name = "user_agent", length = 500)
	private String userAgent;

	@Column(name = "trace_id", length = 64)
	private String traceId;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(columnDefinition = "jsonb")
	private String details;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;
}
