package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import com.megaboreal.authentication.domain.model.EntityStatus;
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
@Table(name = "organizations", schema = "authentication")
public class OrganizationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "matriz_id", nullable = false)
	private MatrizEntity matriz;

	@Column(name = "legal_name", nullable = false, length = 200)
	private String legalName;

	@Column(name = "display_name", nullable = false, length = 200)
	private String displayName;

	@Column(name = "tax_id", length = 20, unique = true)
	private String taxId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EntityStatus status = EntityStatus.ACTIVE;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private Instant updatedAt;
}
