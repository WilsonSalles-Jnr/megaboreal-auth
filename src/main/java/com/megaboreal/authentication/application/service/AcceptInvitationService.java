package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.MembershipType;
import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.AcceptInvitationUseCase;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import com.megaboreal.authentication.domain.port.out.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class AcceptInvitationService implements AcceptInvitationUseCase {

	private final IdentityContextService identityContextService;
	private final InvitationRepository invitationRepository;
	private final OrganizationRepository organizationRepository;
	private final MembershipRepository membershipRepository;
	private final RoleRepository roleRepository;
	private final SecureTokenService secureTokenService;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public AcceptInvitationService(IdentityContextService identityContextService,
			InvitationRepository invitationRepository, OrganizationRepository organizationRepository,
			MembershipRepository membershipRepository, RoleRepository roleRepository,
			SecureTokenService secureTokenService, AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.invitationRepository = invitationRepository;
		this.organizationRepository = organizationRepository;
		this.membershipRepository = membershipRepository;
		this.roleRepository = roleRepository;
		this.secureTokenService = secureTokenService;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Membership accept(String token) {
		User user = identityContextService.currentUser();

		Invitation invitation = invitationRepository.findByTokenHash(secureTokenService.hash(token))
				.orElseThrow(() -> new DomainException(messages.get("error.invitation.invalid")));

		if (invitation.getStatus() == InvitationStatus.PENDING
				&& invitation.getExpiresAt().isBefore(Instant.now())) {
			invitation.setStatus(InvitationStatus.EXPIRED);
			invitationRepository.save(invitation);
			throw new DomainException(messages.get("error.invitation.expired"));
		}
		if (invitation.getStatus() != InvitationStatus.PENDING) {
			throw new DomainException(messages.get("error.invitation.invalid"));
		}
		if (user.getEmail() != null && !user.getEmail().equalsIgnoreCase(invitation.getEmail())) {
			throw new DomainException(messages.get("error.invitation.email.mismatch"));
		}

		Organization organization = organizationRepository.findById(invitation.getOrganizationId())
				.orElseThrow(() -> new DomainException(messages.get("error.organization.not.found")));
		if (organization.getStatus() != EntityStatus.ACTIVE) {
			throw new DomainException(messages.get("error.organization.inactive"));
		}

		Role role = invitation.getRoleId() != null
				? roleRepository.findById(invitation.getRoleId())
						.orElseThrow(() -> new DomainException(messages.get("error.role.not.found")))
				: null;

		Optional<Membership> existing = membershipRepository
				.findByUserIdAndOrganizationId(user.getId(), organization.getId());
		Membership membership;
		if (existing.isPresent() && existing.get().getStatus() != MembershipStatus.REVOKED) {
			throw new DomainException(messages.get("error.membership.already.exists"));
		} else if (existing.isPresent()) {
			membership = existing.get();
			membership.setStatus(MembershipStatus.ACTIVE);
			membership.setRevokedAt(null);
			membership.setMembershipType(MembershipType.MEMBER);
			membership.getRoles().clear();
			if (role != null) {
				membership.getRoles().add(role);
			}
		} else {
			membership = new Membership();
			membership.setUser(user);
			membership.setOrganization(organization);
			membership.setStatus(MembershipStatus.ACTIVE);
			membership.setMembershipType(MembershipType.MEMBER);
			membership.setInvitedBy(invitation.getInvitedBy());
			if (role != null) {
				membership.getRoles().add(role);
			}
		}
		membership = membershipRepository.save(membership);

		invitation.setStatus(InvitationStatus.ACCEPTED);
		invitation.setAcceptedAt(Instant.now());
		invitationRepository.save(invitation);

		auditEvents.record("MEMBERSHIP_ACTIVATED", user.getId(), organization.getId(), "SUCCESS",
				"{\"membershipId\":\"" + membership.getId() + "\"}");
		return membership;
	}
}
