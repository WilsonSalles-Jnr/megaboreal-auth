package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "identity_links", schema = "authentication",
		uniqueConstraints = @UniqueConstraint(name = "uq_identity_links_issuer_subject",
				columnNames = {"issuer", "subject"}))
public class IdentityLinkEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;

	@Column(nullable = false, length = 500)
	private String issuer;

	@Column(nullable = false, length = 255)
	private String subject;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;
}
