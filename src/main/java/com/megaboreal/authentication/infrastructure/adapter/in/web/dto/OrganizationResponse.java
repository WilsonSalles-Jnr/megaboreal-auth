package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.UUID;

public record OrganizationResponse(
		UUID id,
		UUID matrizId,
		String legalName,
		String displayName,
		String taxId,
		String status,
		Instant createdAt) {

	public static OrganizationResponse of(com.megaboreal.authentication.domain.model.Organization org) {
		return new OrganizationResponse(org.getId(), org.getMatrizId(), org.getLegalName(),
				org.getDisplayName(), org.getTaxId(), org.getStatus().name(), org.getCreatedAt());
	}
}
