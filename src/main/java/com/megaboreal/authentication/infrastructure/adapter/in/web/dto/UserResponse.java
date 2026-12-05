package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

public record UserResponse(
		Long id,
		String name,
		String email,
		String profile,
		boolean active) {
}
