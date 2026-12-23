package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.ListInvitationsUseCase;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListInvitationsService implements ListInvitationsUseCase {

	private static final String READ_PERMISSION = "members:read";

	private final IdentityContextService identityContextService;
	private final AuthorizationService authorizationService;
	private final MembershipRepository membershipRepository;
	private final InvitationRepository invitationRepository;

	public ListInvitationsService(IdentityContextService identityContextService,
			AuthorizationService authorizationService, MembershipRepository membershipRepository,
			InvitationRepository invitationRepository) {
		this.identityContextService = identityContextService;
		this.authorizationService = authorizationService;
		this.membershipRepository = membershipRepository;
		this.invitationRepository = invitationRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Invitation> list() {
		User actor = identityContextService.currentUser();

		List<UUID> matrizIds = membershipRepository
				.findByUserIdAndStatus(actor.getId(), MembershipStatus.ACTIVE).stream()
				.map(membership -> membership.getMatriz().getId())
				.distinct()
				.filter(matrizId -> authorizationService.hasPermissionForUser(
						actor.getId(), READ_PERMISSION, matrizId))
				.toList();
		if (matrizIds.isEmpty()) {
			return List.of();
		}
		return invitationRepository.findByMatrizIds(matrizIds);
	}
}
