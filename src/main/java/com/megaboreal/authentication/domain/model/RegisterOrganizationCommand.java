package com.megaboreal.authentication.domain.model;

import java.util.UUID;

public record RegisterOrganizationCommand(
		UUID matrizId,
		String legalName,
		String displayName,
		String taxId) {
}
