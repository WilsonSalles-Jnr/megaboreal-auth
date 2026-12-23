package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MatrizResponse(
		UUID id,
		String name,
		String status,
		Instant createdAt,
		Instant updatedAt) {

	public static MatrizResponse of(com.megaboreal.authentication.domain.model.Matriz matriz) {
		return new MatrizResponse(matriz.getId(), matriz.getName(), matriz.getStatus().name(),
				matriz.getCreatedAt(), matriz.getUpdatedAt());
	}

	public record MembershipView(
			UUID matrizId,
			String matrizName,
			String status,
			List<String> roles) {

		public static MembershipView of(com.megaboreal.authentication.domain.model.Membership membership) {
			return new MembershipView(
					membership.getMatriz().getId(),
					membership.getMatriz().getName(),
					membership.getStatus().name(),
					membership.getRoles().stream().map(r -> r.getCode()).sorted().toList());
		}
	}
}
