package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrganizationResponse(
		UUID id,
		String legalName,
		String displayName,
		String taxId,
		String status,
		Instant createdAt) {

	public static OrganizationResponse of(com.megaboreal.authentication.domain.model.Organization org) {
		return new OrganizationResponse(org.getId(), org.getLegalName(), org.getDisplayName(),
				org.getTaxId(), org.getStatus().name(), org.getCreatedAt());
	}

	public record MembershipView(
			UUID organizationId,
			String organizationName,
			String status,
			List<String> roles) {

		public static MembershipView of(com.megaboreal.authentication.domain.model.Membership membership) {
			return new MembershipView(
					membership.getOrganization().getId(),
					membership.getOrganization().getDisplayName(),
					membership.getStatus().name(),
					membership.getRoles().stream().map(r -> r.getCode()).sorted().toList());
		}
	}
}
