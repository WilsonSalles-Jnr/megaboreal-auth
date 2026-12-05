package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.application.service.AuthenticateClientService;
import com.megaboreal.authentication.application.service.ClientAccountService;
import com.megaboreal.authentication.application.service.RegisterClientService;
import com.megaboreal.authentication.domain.model.Client;
import com.megaboreal.authentication.domain.model.AuthSession;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.AuthResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.ClientRegistrationRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.ClientResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.LoginRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.MessageResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.ResetPasswordRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.TokenRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients")
public class ClientAuthController {

	private final RegisterClientService registerClientService;
	private final AuthenticateClientService authenticateClientService;
	private final ClientAccountService contaClientService;
	private final Messages messages;

	public ClientAuthController(RegisterClientService registerClientService,
			AuthenticateClientService authenticateClientService,
			ClientAccountService contaClientService, Messages messages) {
		this.registerClientService = registerClientService;
		this.authenticateClientService = authenticateClientService;
		this.contaClientService = contaClientService;
		this.messages = messages;
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public ClientResponse register(@Valid @RequestBody ClientRegistrationRequest request) {
		Client client = new Client();
		client.setName(request.name());
		client.setEmail(request.email());
		client.setCpf(request.cpf());
		client.setPasswordHash(request.password());
		client.setPhone(request.phone());

		Client saved = registerClientService.register(client);
		return toResponse(saved);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		AuthSession session = authenticateClientService.authenticate(request.email(), request.password());
		return new AuthResponse(session.token(), session.type(), session.name(), session.email(),
				session.companyId(), session.headquartersId());
	}

	@PostMapping("/verify")
	public MessageResponse verify(@Valid @RequestBody TokenRequest request) {
		contaClientService.verifyEmail(request.token());
		return new MessageResponse(messages.get("msg.email.verified"));
	}

	@PostMapping("/recover-password")
	public MessageResponse recoverPassword(@Valid @RequestBody LoginRequest request) {
		contaClientService.requestPasswordRecovery(request.email());
		return new MessageResponse(messages.get("msg.recovery.requested"));
	}

	@PostMapping("/reset-password")
	public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
		contaClientService.resetPassword(request.token(), request.newPassword());
		return new MessageResponse(messages.get("msg.password.reset"));
	}

	private ClientResponse toResponse(Client client) {
		return new ClientResponse(
				client.getId(), client.getName(), client.getEmail(), client.getCpf(),
				client.getPhone(), client.isEmailVerified());
	}
}
