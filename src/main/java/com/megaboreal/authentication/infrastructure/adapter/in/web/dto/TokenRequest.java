package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record TokenRequest(@NotBlank String token) {
}
