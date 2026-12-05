package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.InvalidCredentialsException;
import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.Client;
import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.model.AuthSession;
import com.megaboreal.authentication.domain.port.in.AuthenticateClientUseCase;
import com.megaboreal.authentication.domain.port.out.ClientRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PasswordHasher;
import com.megaboreal.authentication.domain.port.out.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticateClientService implements AuthenticateClientUseCase {

	private final ClientRepository clientRepository;
	private final PasswordHasher passwordHasher;
	private final TokenService tokenService;
	private final Messages messages;

	public AuthenticateClientService(ClientRepository clientRepository, PasswordHasher passwordHasher,
			TokenService tokenService, Messages messages) {
		this.clientRepository = clientRepository;
		this.passwordHasher = passwordHasher;
		this.tokenService = tokenService;
		this.messages = messages;
	}

	@Override
	@Transactional(readOnly = true)
	public AuthSession authenticate(String email, String password) {
		Client client = clientRepository.findByEmail(email)
				.orElseThrow(() -> new InvalidCredentialsException(
						messages.get("error.invalid.credentials")));

		if (!client.isActive() || !passwordHasher.matches(password, client.getPasswordHash())) {
			throw new InvalidCredentialsException(messages.get("error.invalid.credentials"));
		}
		if (!client.isEmailVerified()) {
			throw new DomainException(messages.get("error.email.not.verified"));
		}

		Principal principal = new Principal(
				Principal.TYPE_CLIENT, client.getId(), client.getName(), client.getEmail(),
				null, null, null);
		String token = tokenService.emitir(principal);

		return new AuthSession(token, Principal.TYPE_CLIENT, client.getName(), client.getEmail(),
				null, null);
	}
}
