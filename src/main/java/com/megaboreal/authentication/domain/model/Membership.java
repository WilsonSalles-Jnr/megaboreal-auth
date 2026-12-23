package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class Membership {

	private UUID id;
	private User user;
	private Matriz matriz;
	private MembershipStatus status = MembershipStatus.INVITED;
	private MembershipType membershipType = MembershipType.MEMBER;
	private UUID invitedBy;
	private Set<Role> roles = new HashSet<>();
	private Set<UUID> organizationScopeIds = new HashSet<>();
	private Set<UUID> branchScopeIds = new HashSet<>();
	private Instant createdAt;
	private Instant updatedAt;
	private Instant revokedAt;
}
