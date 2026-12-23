package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record InviteMembersRequest(
		@NotBlank @Email @Size(max = 320) String email,
		@Size(max = 50) String roleCode,
		@NotEmpty List<@NotNull UUID> matrizIds) {
}
