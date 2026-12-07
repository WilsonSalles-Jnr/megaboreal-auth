package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import com.megaboreal.authentication.domain.model.PlanVersionStatus;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "plan_versions", schema = "authentication",
		uniqueConstraints = @UniqueConstraint(name = "uq_plan_versions_plan_version",
				columnNames = {"plan_id", "version"}))
public class PlanVersionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_id", nullable = false)
	private PlanEntity plan;

	@Column(nullable = false)
	private int version;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PlanVersionStatus status = PlanVersionStatus.ACTIVE;

	@Column(name = "monthly_price", precision = 10, scale = 2)
	private BigDecimal monthlyPrice;

	@Column(name = "effective_from", nullable = false)
	private Instant effectiveFrom;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;
}
