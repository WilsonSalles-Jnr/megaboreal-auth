package com.megaboreal.authentication.infrastructure.adapter.out.security;

import com.megaboreal.authentication.domain.exception.InvalidTokenException;
import com.megaboreal.authentication.domain.model.JsonWebKey;
import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.model.TokenKey;
import com.megaboreal.authentication.domain.model.UserProfile;
import com.megaboreal.authentication.domain.port.out.TokenKeyProvider;
import com.megaboreal.authentication.domain.port.out.TokenService;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenServiceAdapterTest {

	private final TokenKeyProvider keyProvider = new JwtKeyProviderAdapter(
			"test-key-1", "", "", "");
	private final TokenService tokenService = new JwtTokenServiceAdapter(
			keyProvider, "legacy-secret-with-at-least-32-bytes!!", 3600000,
			(code, args) -> code);

	private Principal samplePrincipal() {
		return new Principal(Principal.TYPE_USER, 1L, "Admin", "admin@megaboreal.test",
				10L, 20L, UserProfile.ADMIN);
	}

	@Test
	void emittedTokenIsRs256WithKidAndIssuer() {
		String token = tokenService.emitir(samplePrincipal());

		String headerJson = new String(Base64.getUrlDecoder().decode(token.split("\\.")[0]));
		assertTrue(headerJson.contains("\"alg\":\"RS256\""));
		assertTrue(headerJson.contains("\"kid\":\"test-key-1\""));

		String payloadJson = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]));
		assertTrue(payloadJson.contains("\"iss\":\"megaboreal-auth\""));
		assertTrue(payloadJson.contains("\"type\":\"USER\""));
	}

	@Test
	void emittedTokenRoundTrips() {
		Principal principal = samplePrincipal();
		Principal validated = tokenService.validar(tokenService.emitir(principal));

		assertEquals(principal.email(), validated.email());
		assertEquals(principal.type(), validated.type());
		assertEquals(principal.id(), validated.id());
		assertEquals(principal.companyId(), validated.companyId());
		assertEquals(principal.headquartersId(), validated.headquartersId());
		assertEquals(principal.profile(), validated.profile());
	}

	@Test
	void tamperedTokenIsRejected() {
		String token = tokenService.emitir(samplePrincipal());
		String tampered = token.substring(0, token.length() - 4) + "AAAA";
		assertThrows(InvalidTokenException.class, () -> tokenService.validar(tampered));
	}

	@Test
	void legacyHmacTokenStillValidates() {
		String legacyToken = io.jsonwebtoken.Jwts.builder()
				.subject("legacy@megaboreal.test")
				.claim("type", Principal.TYPE_CLIENT)
				.claim("id", 5L)
				.claim("name", "Legacy")
				.issuedAt(new java.util.Date())
				.expiration(new java.util.Date(System.currentTimeMillis() + 60000))
				.signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
						"legacy-secret-with-at-least-32-bytes!!".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
				.compact();

		Principal principal = tokenService.validar(legacyToken);
		assertEquals("legacy@megaboreal.test", principal.email());
		assertEquals(Principal.TYPE_CLIENT, principal.type());
	}

	@Test
	void jwksContainsOnlyPublicKeyMaterial() {
		List<TokenKey> keys = keyProvider.allKeys();
		assertEquals(1, keys.size());

		TokenKey key = keys.get(0);
		assertNotNull(key.publicKey());
		assertEquals("test-key-1", key.keyId());

		JsonWebKey jwk = JsonWebKey.fromRsa(key.keyId(), key.publicKey());
		assertEquals("RSA", jwk.keyType());
		assertEquals("sig", jwk.use());
		assertEquals("RS256", jwk.algorithm());
		assertNotNull(jwk.modulus());
		assertNotNull(jwk.exponent());
	}
}
