package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.port.in.InviteMemberUseCase;
import com.megaboreal.authentication.domain.port.in.ListOrganizationMembersUseCase;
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
@RequestMapping("/api/organizations/{organizationId}")
public class OrganizationMembersController {

	private final ListOrganizationMembersUseCase listOrganizationMembersUseCase;
	private final InviteMemberUseCase inviteMemberUseCase;
	private final RevokeMembershipUseCase revokeMembershipUseCase;

	public OrganizationMembersController(ListOrganizationMembersUseCase listOrganizationMembersUseCase,
			InviteMemberUseCase inviteMemberUseCase, RevokeMembershipUseCase revokeMembershipUseCase) {
		this.listOrganizationMembersUseCase = listOrganizationMembersUseCase;
		this.inviteMemberUseCase = inviteMemberUseCase;
		this.revokeMembershipUseCase = revokeMembershipUseCase;
	}

	@GetMapping("/members")
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'members:read', #organizationId)")
	public List<MemberResponse> list(@PathVariable UUID organizationId) {
		return listOrganizationMembersUseCase.list(organizationId).stream()
				.map(MemberResponse::of)
				.toList();
	}

	@PostMapping("/invitations")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'members:invite', #organizationId)")
	public InvitationResponse invite(@PathVariable UUID organizationId,
			@Valid @RequestBody InviteMemberRequest request) {
		return InvitationResponse.of(
				inviteMemberUseCase.invite(organizationId, request.email(), request.roleCode()));
	}

	@DeleteMapping("/members/{membershipId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'members:remove', #organizationId)")
	public void revoke(@PathVariable UUID organizationId, @PathVariable UUID membershipId) {
		revokeMembershipUseCase.revoke(organizationId, membershipId);
	}
}
