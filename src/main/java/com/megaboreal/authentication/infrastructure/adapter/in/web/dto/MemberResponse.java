package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MemberResponse(
		UUID membershipId,
		UUID userId,
		String displayName,
		String email,
		String status,
		String membershipType,
		List<String> roles,
		Instant createdAt) {

	public static MemberResponse of(com.megaboreal.authentication.domain.model.Membership membership) {
		var user = membership.getUser();
		return new MemberResponse(
				membership.getId(),
				user != null ? user.getId() : null,
				user != null ? user.getDisplayName() : null,
				user != null ? user.getEmail() : null,
				membership.getStatus().name(),
				membership.getMembershipType().name(),
				membership.getRoles().stream().map(r -> r.getCode()).sorted().toList(),
				membership.getCreatedAt());
	}
}
