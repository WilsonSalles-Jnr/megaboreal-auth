package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.port.in.InviteMemberUseCase;
import com.megaboreal.authentication.domain.port.in.ListMatrizMembersUseCase;
import com.megaboreal.authentication.domain.port.in.RevokeMembershipUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.InvitationResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.InviteMemberRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.MemberResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/matrizes/{matrizId}")
public class MatrizMembersController {

	private final ListMatrizMembersUseCase listMatrizMembersUseCase;
	private final InviteMemberUseCase inviteMemberUseCase;
	private final RevokeMembershipUseCase revokeMembershipUseCase;

	public MatrizMembersController(ListMatrizMembersUseCase listMatrizMembersUseCase,
			InviteMemberUseCase inviteMemberUseCase, RevokeMembershipUseCase revokeMembershipUseCase) {
		this.listMatrizMembersUseCase = listMatrizMembersUseCase;
		this.inviteMemberUseCase = inviteMemberUseCase;
		this.revokeMembershipUseCase = revokeMembershipUseCase;
	}

	@GetMapping("/members")
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'members:read', #matrizId)")
	public List<MemberResponse> list(@PathVariable UUID matrizId) {
		return listMatrizMembersUseCase.list(matrizId).stream()
				.map(MemberResponse::of)
				.toList();
	}

	@PostMapping("/invitations")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'members:invite', #matrizId)")
	public InvitationResponse invite(@PathVariable UUID matrizId,
			@Valid @RequestBody InviteMemberRequest request) {
		return InvitationResponse.of(
				inviteMemberUseCase.invite(request.email(), request.roleCode(), List.of(matrizId)));
	}

	@DeleteMapping("/members/{membershipId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'members:remove', #matrizId)")
	public void revoke(@PathVariable UUID matrizId, @PathVariable UUID membershipId) {
		revokeMembershipUseCase.revoke(matrizId, membershipId);
	}
}
