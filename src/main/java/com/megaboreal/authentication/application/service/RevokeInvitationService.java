package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.exception.ForbiddenException;
import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.RevokeInvitationUseCase;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RevokeInvitationService implements RevokeInvitationUseCase {

	private static final String INVITE_PERMISSION = "members:invite";

	private final IdentityContextService identityContextService;
	private final AuthorizationService authorizationService;
	private final InvitationRepository invitationRepository;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public RevokeInvitationService(IdentityContextService identityContextService,
			AuthorizationService authorizationService, InvitationRepository invitationRepository,
			AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.authorizationService = authorizationService;
		this.invitationRepository = invitationRepository;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public void revoke(UUID invitationId) {
		User actor = identityContextService.currentUser();

		Invitation invitation = invitationRepository.findById(invitationId)
				.orElseThrow(() -> new DomainException(messages.get("error.invitation.not.found")));

		boolean permitted = invitation.getMatrizIds().stream()
				.allMatch(matrizId -> authorizationService.hasPermissionForUser(
						actor.getId(), INVITE_PERMISSION, matrizId));
		if (!permitted) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}

		if (invitation.getStatus() == InvitationStatus.REVOKED) {
			return;
		}
		if (invitation.getStatus() != InvitationStatus.PENDING) {
			throw new DomainException(messages.get("error.invitation.not.pending"));
		}

		invitation.setStatus(InvitationStatus.REVOKED);
		invitation.setRevokedAt(Instant.now());
		invitationRepository.save(invitation);

		auditEvents.record("INVITATION_REVOKED", actor.getId(), null, "SUCCESS",
				"{\"invitationId\":\"" + invitationId + "\",\"matrizIds\":"
						+ invitation.getMatrizIds().stream().map(id -> "\"" + id + "\"")
						.collect(Collectors.joining(",", "[", "]")) + "}");
	}
}
