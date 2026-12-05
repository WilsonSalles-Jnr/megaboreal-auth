package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.Client;
import com.megaboreal.authentication.domain.port.in.RegisterClientUseCase;
import com.megaboreal.authentication.domain.port.out.ClientRepository;
import com.megaboreal.authentication.domain.port.out.EmailSender;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class RegisterClientService implements RegisterClientUseCase {

	private static final long VERIFICATION_TOKEN_VALIDITY_HOURS = 24;

	private final ClientRepository clientRepository;
	private final PasswordHasher passwordHasher;
	private final EmailSender emailSender;
	private final Messages messages;

	public RegisterClientService(ClientRepository clientRepository, PasswordHasher passwordHasher,
			EmailSender emailSender, Messages messages) {
		this.clientRepository = clientRepository;
		this.passwordHasher = passwordHasher;
		this.emailSender = emailSender;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Client register(Client client) {
		if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
			throw new DomainException(messages.get("error.email.already.registered"));
		}
		if (clientRepository.findByCpf(client.getCpf()).isPresent()) {
			throw new DomainException(messages.get("error.cpf.already.registered"));
		}

		client.setId(null);
		client.setPasswordHash(passwordHasher.hash(client.getPasswordHash()));
		client.setActive(true);
		client.setEmailVerified(false);

		String token = TokenGenerator.generate();
		client.setVerificationToken(token);
		client.setVerificationTokenExpiresAt(
				Instant.now().plus(VERIFICATION_TOKEN_VALIDITY_HOURS, ChronoUnit.HOURS));
		client.setPasswordResetToken(null);
		client.setPasswordResetTokenExpiresAt(null);

		Client saved = clientRepository.save(client);

		emailSender.enviar(saved.getEmail(),
				messages.get("email.verification.subject"),
				messages.get("email.verification.body", saved.getName(), token));

		return saved;
	}
}
