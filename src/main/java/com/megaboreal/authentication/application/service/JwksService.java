package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.JsonWebKey;
import com.megaboreal.authentication.domain.port.in.GetJwksUseCase;
import com.megaboreal.authentication.domain.port.out.TokenKeyProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JwksService implements GetJwksUseCase {

	private final TokenKeyProvider tokenKeyProvider;

	public JwksService(TokenKeyProvider tokenKeyProvider) {
		this.tokenKeyProvider = tokenKeyProvider;
	}

	@Override
	public List<JsonWebKey> publicKeys() {
		return tokenKeyProvider.allKeys().stream()
				.map(key -> JsonWebKey.fromRsa(key.keyId(), key.publicKey()))
				.toList();
	}
}
