package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.util.List;
import java.util.UUID;

public record MeResponse(
		UUID id,
		String displayName,
		String email,
		String status,
		List<MembershipSummary> memberships) {

	public record MembershipSummary(
			UUID membershipId,
			UUID matrizId,
			String matrizName,
			String status,
			List<String> roles,
			List<String> permissions) {
	}
}
