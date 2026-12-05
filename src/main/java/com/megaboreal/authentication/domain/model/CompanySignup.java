package com.megaboreal.authentication.domain.model;

public record CompanySignup(
		String headquartersName,
		String headquartersCnpj,
		String planCode,
		String companyName,
		String companyCnpj,
		String adminName,
		String adminEmail,
		String adminPassword) {
}
