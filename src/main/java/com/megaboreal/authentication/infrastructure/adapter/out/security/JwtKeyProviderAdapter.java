package com.megaboreal.authentication.infrastructure.adapter.out.security;

import com.megaboreal.authentication.domain.model.TokenKey;
import com.megaboreal.authentication.domain.port.out.TokenKeyProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class JwtKeyProviderAdapter implements TokenKeyProvider {

	private static final Logger log = LoggerFactory.getLogger(JwtKeyProviderAdapter.class);
	private static final String DEFAULT_KEY_ID = "megaboreal-key-1";

	private final TokenKey current;
	private final Map<String, TokenKey> keysById;

	public JwtKeyProviderAdapter(
			@Value("${jwt.key-id:megaboreal-key-1}") String keyId,
			@Value("${jwt.private-key:}") String privateKeyPem,
			@Value("${jwt.public-key:}") String publicKeyPem,
			@Value("${jwt.extra-public-keys:}") String extraPublicKeys) {

		this.keysById = new LinkedHashMap<>();

		if (privateKeyPem.isBlank() || publicKeyPem.isBlank()) {
			log.warn("jwt.private-key/jwt.public-key not configured — generating ephemeral RSA key pair. "
					+ "Tokens will be invalidated on restart. Set JWT_PRIVATE_KEY/JWT_PUBLIC_KEY in production.");
			KeyPair pair = generateRsaKeyPair();
			this.current = new TokenKey(keyId,
					(RSAPrivateKey) pair.getPrivate(), (RSAPublicKey) pair.getPublic());
		} else {
			this.current = new TokenKey(keyId,
					parsePrivateKey(privateKeyPem), parsePublicKey(publicKeyPem));
		}
		this.keysById.put(current.keyId(), current);

		for (String entry : extraPublicKeys.split(";")) {
			String trimmed = entry.trim();
			if (trimmed.isEmpty()) {
				continue;
			}
			int sep = trimmed.indexOf('=');
			if (sep <= 0) {
				log.warn("Ignoring malformed jwt.extra-public-keys entry: {}", trimmed);
				continue;
			}
			String extraKid = trimmed.substring(0, sep).trim();
			String extraPem = trimmed.substring(sep + 1).trim();
			TokenKey extra = new TokenKey(extraKid, null, parsePublicKey(extraPem));
			this.keysById.put(extraKid, extra);
			log.info("Loaded additional JWT verification key: {}", extraKid);
		}
	}

	@Override
	public TokenKey currentSigningKey() {
		return current;
	}

	@Override
	public List<TokenKey> allKeys() {
		return new ArrayList<>(keysById.values());
	}

	@Override
	public Optional<TokenKey> findByKeyId(String keyId) {
		return Optional.ofNullable(keysById.get(keyId));
	}

	private static KeyPair generateRsaKeyPair() {
		try {
			KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
			generator.initialize(2048);
			return generator.generateKeyPair();
		} catch (Exception e) {
			throw new IllegalStateException("Failed to generate ephemeral RSA key pair", e);
		}
	}

	private static RSAPrivateKey parsePrivateKey(String pem) {
		try {
			byte[] der = decodePemOrBase64(pem);
			return (RSAPrivateKey) KeyFactory.getInstance("RSA")
					.generatePrivate(new PKCS8EncodedKeySpec(der));
		} catch (Exception e) {
			throw new IllegalStateException("Invalid jwt.private-key (expected PKCS8 PEM or base64)", e);
		}
	}

	private static RSAPublicKey parsePublicKey(String pem) {
		try {
			byte[] der = decodePemOrBase64(pem);
			return (RSAPublicKey) KeyFactory.getInstance("RSA")
					.generatePublic(new X509EncodedKeySpec(der));
		} catch (Exception e) {
			throw new IllegalStateException("Invalid jwt.public-key (expected X509 PEM or base64)", e);
		}
	}

	private static byte[] decodePemOrBase64(String value) {
		String normalized = value.replace("\\n", "\n");
		StringBuilder b64 = new StringBuilder();
		for (String line : normalized.split("\\R")) {
			String trimmed = line.trim();
			if (trimmed.isEmpty() || trimmed.startsWith("-----")) {
				continue;
			}
			b64.append(trimmed);
		}
		return Base64.getDecoder().decode(b64.toString());
	}
}
