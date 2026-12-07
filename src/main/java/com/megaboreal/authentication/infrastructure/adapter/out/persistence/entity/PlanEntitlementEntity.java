package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import com.megaboreal.authentication.domain.model.EntitlementValueType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "plan_entitlements", schema = "authentication",
		uniqueConstraints = @UniqueConstraint(name = "uq_plan_entitlements_version_key",
				columnNames = {"plan_version_id", "entitlement_key"}))
public class PlanEntitlementEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_version_id", nullable = false)
	private PlanVersionEntity planVersion;

	@Column(name = "entitlement_key", nullable = false, length = 100)
	private String entitlementKey;

	@Enumerated(EnumType.STRING)
	@Column(name = "value_type", nullable = false, length = 20)
	private EntitlementValueType valueType;

	@Column(nullable = false, length = 255)
	private String value;

	@Column(name = "effective_from")
	private Instant effectiveFrom;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;
}
