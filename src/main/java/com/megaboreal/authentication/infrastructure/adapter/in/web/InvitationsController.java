package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.port.in.AcceptInvitationUseCase;
import com.megaboreal.authentication.domain.port.in.InviteMemberUseCase;
import com.megaboreal.authentication.domain.port.in.ListInvitationsUseCase;
import com.megaboreal.authentication.domain.port.in.RevokeInvitationUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.AcceptInvitationRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.InvitationResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.InviteMembersRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.MemberResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/invitations")
public class InvitationsController {

	private final AcceptInvitationUseCase acceptInvitationUseCase;
	private final InviteMemberUseCase inviteMemberUseCase;
	private final ListInvitationsUseCase listInvitationsUseCase;
	private final RevokeInvitationUseCase revokeInvitationUseCase;

	public InvitationsController(AcceptInvitationUseCase acceptInvitationUseCase,
			InviteMemberUseCase inviteMemberUseCase, ListInvitationsUseCase listInvitationsUseCase,
			RevokeInvitationUseCase revokeInvitationUseCase) {
		this.acceptInvitationUseCase = acceptInvitationUseCase;
		this.inviteMemberUseCase = inviteMemberUseCase;
		this.listInvitationsUseCase = listInvitationsUseCase;
		this.revokeInvitationUseCase = revokeInvitationUseCase;
	}

	@GetMapping
	public List<InvitationResponse> list() {
		return listInvitationsUseCase.list().stream()
				.map(InvitationResponse::of)
				.toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public InvitationResponse invite(@Valid @RequestBody InviteMembersRequest request) {
		return InvitationResponse.of(inviteMemberUseCase.invite(
				request.email(), request.roleCode(), request.matrizIds()));
	}

	@DeleteMapping("/{invitationId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void revoke(@PathVariable UUID invitationId) {
		revokeInvitationUseCase.revoke(invitationId);
	}

	@PostMapping("/accept")
	public List<MemberResponse> accept(@Valid @RequestBody AcceptInvitationRequest request) {
		return acceptInvitationUseCase.accept(request.token()).stream()
				.map(MemberResponse::of)
				.toList();
	}
}
