package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InviteMemberRequest(
		@NotBlank @Email @Size(max = 320) String email,
		@Size(max = 50) String roleCode) {
}
