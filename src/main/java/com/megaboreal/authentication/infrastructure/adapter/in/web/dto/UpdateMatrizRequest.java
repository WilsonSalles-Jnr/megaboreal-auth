package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import com.megaboreal.authentication.domain.model.EntityStatus;
import jakarta.validation.constraints.Size;

public record UpdateMatrizRequest(
		@Size(max = 200) String name,
		EntityStatus status) {
}
