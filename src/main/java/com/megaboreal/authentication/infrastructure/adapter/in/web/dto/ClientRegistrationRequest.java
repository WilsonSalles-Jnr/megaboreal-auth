package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRegistrationRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotBlank @Size(min = 11, max = 14) String cpf,
		@NotBlank @Size(min = 8, max = 72) String password,
		String phone) {
}
