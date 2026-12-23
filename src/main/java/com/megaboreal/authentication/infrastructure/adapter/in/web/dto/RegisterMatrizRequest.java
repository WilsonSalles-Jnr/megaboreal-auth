package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import com.megaboreal.authentication.domain.model.Matriz;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterMatrizRequest(
		@NotBlank @Size(max = 200) @Pattern(regexp = Matriz.NAME_PATTERN,
				message = "name must contain only lowercase letters, numbers and single hyphens")
		String name,
		@NotBlank @Size(max = 20) String planCode) {
}
