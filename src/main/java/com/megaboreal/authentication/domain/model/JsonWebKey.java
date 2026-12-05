package com.megaboreal.authentication.domain.model;

import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

public record JsonWebKey(String keyId, String keyType, String use, String algorithm,
		String modulus, String exponent) {

	public static JsonWebKey fromRsa(String keyId, RSAPublicKey publicKey) {
		return new JsonWebKey(keyId, "RSA", "sig", "RS256",
				base64UrlUInt(publicKey.getModulus()),
				base64UrlUInt(publicKey.getPublicExponent()));
	}

	private static String base64UrlUInt(java.math.BigInteger value) {
		byte[] bytes = value.toByteArray();
		int offset = bytes.length > 1 && bytes[0] == 0 ? 1 : 0;
		return Base64.getUrlEncoder().withoutPadding()
				.encodeToString(java.util.Arrays.copyOfRange(bytes, offset, bytes.length));
	}
}
