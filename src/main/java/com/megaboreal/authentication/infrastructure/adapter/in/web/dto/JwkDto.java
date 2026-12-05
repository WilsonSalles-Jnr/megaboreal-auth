package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import com.megaboreal.authentication.domain.model.JsonWebKey;

public record JwkDto(String kty, String kid, String use, String alg, String n, String e) {

	public static JwkDto from(JsonWebKey jwk) {
		return new JwkDto(jwk.keyType(), jwk.keyId(), jwk.use(), jwk.algorithm(),
				jwk.modulus(), jwk.exponent());
	}
}
