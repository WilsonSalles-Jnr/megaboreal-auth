package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import com.megaboreal.authentication.domain.model.SubscriptionStatus;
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
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "subscriptions", schema = "authentication")
public class SubscriptionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "organization_id", nullable = false)
	private OrganizationEntity organization;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_version_id", nullable = false)
	private PlanVersionEntity planVersion;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SubscriptionStatus status = SubscriptionStatus.TRIAL;

	@Column(name = "current_period_start")
	private Instant currentPeriodStart;

	@Column(name = "current_period_end")
	private Instant currentPeriodEnd;

	@Column(name = "grace_period_until")
	private Instant gracePeriodUntil;

	@Column(name = "billing_customer_ref", length = 100)
	private String billingCustomerRef;

	@Column(name = "billing_subscription_ref", length = 100)
	private String billingSubscriptionRef;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private Instant updatedAt;
}
