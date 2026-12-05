package com.megaboreal.authentication.infrastructure.adapter.out.security;

import com.megaboreal.authentication.domain.exception.InvalidTokenException;
import com.megaboreal.authentication.domain.model.UserProfile;
import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.model.TokenKey;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.TokenKeyProvider;
import com.megaboreal.authentication.domain.port.out.TokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class JwtTokenServiceAdapter implements TokenService {

	private static final String ISSUER = "megaboreal-auth";
	private static final Pattern ALG_PATTERN = Pattern.compile("\"alg\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern KID_PATTERN = Pattern.compile("\"kid\"\\s*:\\s*\"([^\"]+)\"");

	private final TokenKeyProvider keyProvider;
	private final SecretKey legacyKey;
	private final long expirationMs;
	private final Messages messages;

	public JwtTokenServiceAdapter(TokenKeyProvider keyProvider,
			@Value("${jwt.secret:}") String legacySecret,
			@Value("${jwt.expiration-ms:86400000}") long expirationMs, Messages messages) {
		this.keyProvider = keyProvider;
		this.legacyKey = legacySecret.isBlank() ? null
				: Keys.hmacShaKeyFor(legacySecret.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;
		this.messages = messages;
	}

	@Override
	public String emitir(Principal principal) {
		TokenKey signingKey = keyProvider.currentSigningKey();
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(principal.email())
				.issuer(ISSUER)
				.header().add("kid", signingKey.keyId()).and()
				.claim("type", principal.type())
				.claim("id", principal.id())
				.claim("name", principal.name())
				.claim("companyId", principal.companyId())
				.claim("headquartersId", principal.headquartersId())
				.claim("profile", principal.profile() != null ? principal.profile().name() : null)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusMillis(expirationMs)))
				.signWith((RSAPrivateKey) signingKey.privateKey(), Jwts.SIG.RS256)
				.compact();
	}

	@Override
	public Principal validar(String token) {
		try {
			Claims claims = parseClaims(token);

			String profile = claims.get("profile", String.class);
			return new Principal(
					claims.get("type", String.class),
					claims.get("id", Long.class),
					claims.get("name", String.class),
					claims.getSubject(),
					claims.get("companyId", Long.class),
					claims.get("headquartersId", Long.class),
					profile != null ? UserProfile.valueOf(profile) : null);
		} catch (InvalidTokenException e) {
			throw e;
		} catch (Exception e) {
			throw new InvalidTokenException(messages.get("error.token.jwt.invalid"));
		}
	}

	private Claims parseClaims(String token) {
		String headerJson = decodeHeader(token);
		String alg = extract(headerJson, ALG_PATTERN);
		String kid = extract(headerJson, KID_PATTERN);

		if ("RS256".equals(alg)) {
			TokenKey key = kid != null
					? keyProvider.findByKeyId(kid).orElseThrow(this::invalidToken)
					: keyProvider.currentSigningKey();
			return Jwts.parser()
					.verifyWith((RSAPublicKey) key.publicKey())
					.build()
					.parseSignedClaims(token)
					.getPayload();
		}

		if ("HS256".equals(alg) && legacyKey != null) {
			return Jwts.parser()
					.verifyWith(legacyKey)
					.build()
					.parseSignedClaims(token)
					.getPayload();
		}

		throw invalidToken();
	}

	private String decodeHeader(String token) {
		String[] parts = token.split("\\.");
		if (parts.length < 2) {
			throw invalidToken();
		}
		return new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
	}

	private String extract(String json, Pattern pattern) {
		Matcher matcher = pattern.matcher(json);
		return matcher.find() ? matcher.group(1) : null;
	}

	private InvalidTokenException invalidToken() {
		return new InvalidTokenException(messages.get("error.token.jwt.invalid"));
	}
}
