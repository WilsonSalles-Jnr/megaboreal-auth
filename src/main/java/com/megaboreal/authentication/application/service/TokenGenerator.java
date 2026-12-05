package com.megaboreal.authentication.application.service;

import java.security.SecureRandom;

final class TokenGenerator {

	private static final SecureRandom RANDOM = new SecureRandom();

	private TokenGenerator() {
	}

	static String generate() {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		StringBuilder sb = new StringBuilder(64);
		for (byte b : bytes) {
			sb.append(Character.forDigit((b >> 4) & 0xF, 16));
			sb.append(Character.forDigit(b & 0xF, 16));
		}
		return sb.toString();
	}
}
