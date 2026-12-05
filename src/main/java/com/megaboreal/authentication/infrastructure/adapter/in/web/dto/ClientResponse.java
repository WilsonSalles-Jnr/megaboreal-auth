package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

public record ClientResponse(
		Long id,
		String name,
		String email,
		String cpf,
		String phone,
		boolean emailVerified) {
}
