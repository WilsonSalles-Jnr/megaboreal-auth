package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.port.in.AcceptInvitationUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.AcceptInvitationRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.MemberResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invitations")
public class InvitationsController {

	private final AcceptInvitationUseCase acceptInvitationUseCase;

	public InvitationsController(AcceptInvitationUseCase acceptInvitationUseCase) {
		this.acceptInvitationUseCase = acceptInvitationUseCase;
	}

	@PostMapping("/accept")
	public MemberResponse accept(@Valid @RequestBody AcceptInvitationRequest request) {
		return MemberResponse.of(acceptInvitationUseCase.accept(request.token()));
	}
}
