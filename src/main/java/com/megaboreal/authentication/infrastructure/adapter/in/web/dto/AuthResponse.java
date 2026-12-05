package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

public record AuthResponse(
		String token,
		String type,
		String name,
		String email,
		Long companyId,
		Long headquartersId) {
}
