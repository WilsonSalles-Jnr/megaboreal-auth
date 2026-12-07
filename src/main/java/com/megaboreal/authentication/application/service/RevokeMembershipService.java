package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.exception.ForbiddenException;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.RevokeMembershipUseCase;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RevokeMembershipService implements RevokeMembershipUseCase {

	private final IdentityContextService identityContextService;
	private final AuthorizationService authorizationService;
	private final MembershipRepository membershipRepository;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public RevokeMembershipService(IdentityContextService identityContextService,
			AuthorizationService authorizationService, MembershipRepository membershipRepository,
			AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.authorizationService = authorizationService;
		this.membershipRepository = membershipRepository;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public void revoke(UUID organizationId, UUID membershipId) {
		User actor = identityContextService.currentUser();
		if (!authorizationService.hasPermissionForUser(actor.getId(), "members:remove", organizationId)) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}

		Membership membership = membershipRepository.findById(membershipId)
				.orElseThrow(() -> new DomainException(messages.get("error.membership.not.found")));
		if (membership.getOrganization() == null
				|| !organizationId.equals(membership.getOrganization().getId())) {
			throw new DomainException(messages.get("error.membership.not.found"));
		}
		if (membership.getStatus() == MembershipStatus.REVOKED) {
			return;
		}

		boolean isOwner = membership.getRoles().stream().anyMatch(role -> "OWNER".equals(role.getCode()));
		if (isOwner && membershipRepository.countActiveOwners(organizationId) <= 1) {
			throw new DomainException(messages.get("error.last.owner"));
		}

		membership.setStatus(MembershipStatus.REVOKED);
		membership.setRevokedAt(Instant.now());
		membershipRepository.save(membership);

		auditEvents.record("MEMBERSHIP_REVOKED", actor.getId(), organizationId, "SUCCESS",
				"{\"membershipId\":\"" + membershipId + "\"}");
	}
}
