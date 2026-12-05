package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotBlank @Size(min = 8, max = 72) String password) {
}
