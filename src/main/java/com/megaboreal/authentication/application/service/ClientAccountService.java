package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.exception.InvalidTokenException;
import com.megaboreal.authentication.domain.model.Client;
import com.megaboreal.authentication.domain.port.in.ManageClientAccountUseCase;
import com.megaboreal.authentication.domain.port.out.ClientRepository;
import com.megaboreal.authentication.domain.port.out.EmailSender;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class ClientAccountService implements ManageClientAccountUseCase {

	private static final long RECOVERY_TOKEN_VALIDITY_MINUTES = 60;

	private final ClientRepository clientRepository;
	private final PasswordHasher passwordHasher;
	private final EmailSender emailSender;
	private final Messages messages;

	public ClientAccountService(ClientRepository clientRepository, PasswordHasher passwordHasher,
			EmailSender emailSender, Messages messages) {
		this.clientRepository = clientRepository;
		this.passwordHasher = passwordHasher;
		this.emailSender = emailSender;
		this.messages = messages;
	}

	@Override
	@Transactional
	public void verifyEmail(String token) {
		Client client = clientRepository.findByVerificationToken(token)
				.orElseThrow(() -> new InvalidTokenException(
						messages.get("error.token.verification.invalid")));

		if (client.getVerificationTokenExpiresAt() == null
				|| client.getVerificationTokenExpiresAt().isBefore(Instant.now())) {
			throw new InvalidTokenException(messages.get("error.token.verification.expired"));
		}

		client.setEmailVerified(true);
		client.setVerificationToken(null);
		client.setVerificationTokenExpiresAt(null);
		clientRepository.save(client);
	}

	@Override
	@Transactional
	public void requestPasswordRecovery(String email) {
		clientRepository.findByEmail(email).ifPresent(client -> {
			if (!client.isActive()) {
				return;
			}
			String token = TokenGenerator.generate();
			client.setPasswordResetToken(token);
			client.setPasswordResetTokenExpiresAt(
					Instant.now().plus(RECOVERY_TOKEN_VALIDITY_MINUTES, ChronoUnit.MINUTES));
			clientRepository.save(client);

			emailSender.enviar(client.getEmail(),
					messages.get("email.recovery.subject"),
					messages.get("email.recovery.body", client.getName(), token));
		});
	}

	@Override
	@Transactional
	public void resetPassword(String token, String newPassword) {
		Client client = clientRepository.findByPasswordResetToken(token)
				.orElseThrow(() -> new InvalidTokenException(
						messages.get("error.token.recovery.invalid")));

		if (client.getPasswordResetTokenExpiresAt() == null
				|| client.getPasswordResetTokenExpiresAt().isBefore(Instant.now())) {
			throw new InvalidTokenException(messages.get("error.token.recovery.expired"));
		}
		if (newPassword == null || newPassword.length() < 8) {
			throw new DomainException(messages.get("error.password.too.short"));
		}

		client.setPasswordHash(passwordHasher.hash(newPassword));
		client.setPasswordResetToken(null);
		client.setPasswordResetTokenExpiresAt(null);
		clientRepository.save(client);
	}
}
