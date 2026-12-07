package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterOrganizationRequest(
		@NotBlank @Size(max = 200) String legalName,
		@Size(max = 200) String displayName,
		@Size(max = 20) String taxId,
		@NotBlank @Size(max = 20) String planCode) {
}
