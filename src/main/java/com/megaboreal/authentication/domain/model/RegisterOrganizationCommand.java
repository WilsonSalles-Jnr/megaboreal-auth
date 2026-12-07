package com.megaboreal.authentication.domain.model;

public record RegisterOrganizationCommand(
		String legalName,
		String displayName,
		String taxId,
		String planCode) {
}
