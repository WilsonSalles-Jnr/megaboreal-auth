package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.application.service.JwksService;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.JwkDto;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.JwksResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class JwksController {

	private final JwksService jwksService;

	public JwksController(JwksService jwksService) {
		this.jwksService = jwksService;
	}

	@GetMapping("/.well-known/jwks.json")
	public ResponseEntity<JwksResponse> jwks(HttpServletRequest request) {
		List<JwkDto> keys = jwksService.publicKeys().stream()
				.map(JwkDto::from)
				.toList();
		JwksResponse body = new JwksResponse(keys);
		String etag = "\"" + sha256(body.toString()) + "\"";

		if (etag.equals(request.getHeader("If-None-Match"))) {
			return ResponseEntity.status(HttpStatus.NOT_MODIFIED)
					.eTag(etag)
					.cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePublic())
					.build();
		}
		return ResponseEntity.ok()
				.eTag(etag)
				.cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePublic())
				.body(body);
	}

	private static String sha256(String value) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(value.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
