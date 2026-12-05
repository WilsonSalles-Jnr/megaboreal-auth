package com.megaboreal.authentication.infrastructure.adapter.out.security;

import com.megaboreal.authentication.domain.exception.InvalidTokenException;
import com.megaboreal.authentication.domain.model.UserProfile;
import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.TokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenServiceAdapter implements TokenService {

	private final SecretKey key;
	private final long expirationMs;
	private final Messages messages;

	public JwtTokenServiceAdapter(@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration-ms:86400000}") long expirationMs, Messages messages) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;
		this.messages = messages;
	}

	@Override
	public String emitir(Principal principal) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(principal.email())
				.claim("type", principal.type())
				.claim("id", principal.id())
				.claim("name", principal.name())
				.claim("companyId", principal.companyId())
				.claim("headquartersId", principal.headquartersId())
				.claim("profile", principal.profile() != null ? principal.profile().name() : null)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusMillis(expirationMs)))
				.signWith(key)
				.compact();
	}

	@Override
	public Principal validar(String token) {
		try {
			Claims claims = Jwts.parser()
					.verifyWith(key)
					.build()
					.parseSignedClaims(token)
					.getPayload();

			String profile = claims.get("profile", String.class);
			return new Principal(
					claims.get("type", String.class),
					claims.get("id", Long.class),
					claims.get("name", String.class),
					claims.getSubject(),
					claims.get("companyId", Long.class),
					claims.get("headquartersId", Long.class),
					profile != null ? UserProfile.valueOf(profile) : null);
		} catch (Exception e) {
			throw new InvalidTokenException(messages.get("error.token.jwt.invalid"));
		}
	}
}
