package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.ForbiddenException;
import com.megaboreal.authentication.domain.model.IdentityLink;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.model.UserStatus;
import com.megaboreal.authentication.domain.port.out.IdentityLinkRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class IdentityContextService {

	private final IdentityLinkRepository identityLinkRepository;
	private final UserRepository userRepository;
	private final Messages messages;

	public IdentityContextService(IdentityLinkRepository identityLinkRepository,
			UserRepository userRepository, Messages messages) {
		this.identityLinkRepository = identityLinkRepository;
		this.userRepository = userRepository;
		this.messages = messages;
	}

	@Transactional
	public User currentUser() {
		Map<String, Object> claims = claims(SecurityContextHolder.getContext().getAuthentication());
		if (claims == null) {
			throw new ForbiddenException(messages.get("error.unauthenticated"));
		}

		String issuer = claimAsString(claims, "iss");
		String subject = claimAsString(claims, "sub");
		if (issuer == null || subject == null || subject.isBlank()) {
			throw new ForbiddenException(messages.get("error.unauthenticated"));
		}

		return identityLinkRepository.findByIssuerAndSubject(issuer, subject)
				.map(link -> userRepository.findById(link.getUserId())
						.orElseThrow(() -> new ForbiddenException(messages.get("error.unauthenticated"))))
				.map(this::assertUsable)
				.orElseGet(() -> provision(claims, issuer, subject));
	}

	private Map<String, Object> claims(Authentication authentication) {
		if (authentication == null) {
			return null;
		}
		Object principal = authentication.getPrincipal();
		if (principal instanceof Jwt jwt) {
			return jwt.getClaims();
		}
		if (principal instanceof OAuth2AuthenticatedPrincipal oauth2Principal) {
			return oauth2Principal.getAttributes();
		}
		return null;
	}

	private String claimAsString(Map<String, Object> claims, String name) {
		Object value = claims.get(name);
		return value instanceof String s ? s : null;
	}

	private User assertUsable(User user) {
		if (user.getStatus() == UserStatus.DISABLED || user.getStatus() == UserStatus.LOCKED) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}
		return user;
	}

	private User provision(Map<String, Object> claims, String issuer, String subject) {
		String email = claimAsString(claims, "email");
		String name = claimAsString(claims, "name");
		if (name == null || name.isBlank()) {
			name = email != null ? email : subject;
		}

		User user = new User();
		user.setStatus(UserStatus.ACTIVE);
		user.setDisplayName(name);
		user.setEmail(email);
		user = userRepository.save(user);

		IdentityLink link = new IdentityLink();
		link.setUserId(user.getId());
		link.setIssuer(issuer);
		link.setSubject(subject);
		identityLinkRepository.save(link);
		return user;
	}
}
