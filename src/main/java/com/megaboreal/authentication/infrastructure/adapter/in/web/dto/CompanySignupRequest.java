package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanySignupRequest(
		@NotBlank String headquartersName,
		@NotBlank @Size(min = 11, max = 14) String headquartersCnpj,
		@NotBlank String planCode,
		@NotBlank String companyName,
		@NotBlank @Size(min = 11, max = 14) String companyCnpj,
		@NotBlank String adminName,
		@NotBlank @Email String adminEmail,
		@NotBlank @Size(min = 8, max = 72) String adminPassword) {
}
