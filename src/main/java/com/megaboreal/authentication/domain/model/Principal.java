package com.megaboreal.authentication.domain.model;

public record Principal(
		String type,
		Long id,
		String name,
		String email,
		Long companyId,
		UserProfile profile) {

	public static final String TYPE_CLIENT = "CLIENT";
	public static final String TYPE_USER = "USER";
}
