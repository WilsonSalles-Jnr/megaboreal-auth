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
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
			throw new ForbiddenException(messages.get("error.unauthenticated"));
		}

		String issuer = jwt.getIssuer() != null ? jwt.getIssuer().toString() : null;
		String subject = jwt.getSubject();
		if (issuer == null || subject == null || subject.isBlank()) {
			throw new ForbiddenException(messages.get("error.unauthenticated"));
		}

		return identityLinkRepository.findByIssuerAndSubject(issuer, subject)
				.map(link -> userRepository.findById(link.getUserId())
						.orElseThrow(() -> new ForbiddenException(messages.get("error.unauthenticated"))))
				.map(this::assertUsable)
				.orElseGet(() -> provision(jwt, issuer, subject));
	}

	private User assertUsable(User user) {
		if (user.getStatus() == UserStatus.DISABLED || user.getStatus() == UserStatus.LOCKED) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}
		return user;
	}

	private User provision(Jwt jwt, String issuer, String subject) {
		String email = jwt.getClaimAsString("email");
		String name = jwt.getClaimAsString("name");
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
