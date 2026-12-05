package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.InvalidCredentialsException;
import com.megaboreal.authentication.domain.model.AuthSession;
import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.AuthenticateUserUseCase;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PasswordHasher;
import com.megaboreal.authentication.domain.port.out.TokenService;
import com.megaboreal.authentication.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticateUserService implements AuthenticateUserUseCase {

	private final UserRepository userRepository;
	private final PasswordHasher passwordHasher;
	private final TokenService tokenService;
	private final Messages messages;

	public AuthenticateUserService(UserRepository userRepository, PasswordHasher passwordHasher,
			TokenService tokenService, Messages messages) {
		this.userRepository = userRepository;
		this.passwordHasher = passwordHasher;
		this.tokenService = tokenService;
		this.messages = messages;
	}

	@Override
	@Transactional(readOnly = true)
	public AuthSession authenticate(String email, String password) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new InvalidCredentialsException(
						messages.get("error.invalid.credentials")));

		if (!user.isActive() || !passwordHasher.matches(password, user.getPasswordHash())) {
			throw new InvalidCredentialsException(messages.get("error.invalid.credentials"));
		}

		Long companyId = user.getCompany() != null ? user.getCompany().getId() : null;
		Long headquartersId = user.getHeadquarters() != null ? user.getHeadquarters().getId() : null;

		Principal principal = new Principal(
				Principal.TYPE_USER, user.getId(), user.getName(), user.getEmail(),
				companyId, headquartersId, user.getProfile());
		String token = tokenService.emitir(principal);

		return new AuthSession(token, Principal.TYPE_USER, user.getName(), user.getEmail(),
				companyId, headquartersId);
	}
}
