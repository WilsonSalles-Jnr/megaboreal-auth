package com.megaboreal.authentication.domain.model;

public record AuthSession(
		String token,
		String type,
		String name,
		String email,
		Long companyId,
		Long headquartersId) {
}
