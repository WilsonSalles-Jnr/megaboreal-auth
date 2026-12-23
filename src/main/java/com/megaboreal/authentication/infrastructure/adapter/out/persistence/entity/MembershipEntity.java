package com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity;

import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.MembershipType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "memberships", schema = "authentication",
		uniqueConstraints = @UniqueConstraint(name = "uq_memberships_user_matriz",
				columnNames = {"user_id", "matriz_id"}))
public class MembershipEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "matriz_id", nullable = false)
	private MatrizEntity matriz;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MembershipStatus status = MembershipStatus.INVITED;

	@Enumerated(EnumType.STRING)
	@Column(name = "membership_type", nullable = false, length = 30)
	private MembershipType membershipType = MembershipType.MEMBER;

	@Column(name = "invited_by")
	private UUID invitedBy;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "membership_roles", schema = "authentication",
			joinColumns = @JoinColumn(name = "membership_id"),
			inverseJoinColumns = @JoinColumn(name = "role_id"))
	private Set<RoleEntity> roles = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "membership_organization_scopes", schema = "authentication",
			joinColumns = @JoinColumn(name = "membership_id"),
			inverseJoinColumns = @JoinColumn(name = "organization_id"))
	private Set<OrganizationEntity> organizationScopes = new HashSet<>();

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private Instant updatedAt;

	@Column(name = "revoked_at")
	private Instant revokedAt;
}
