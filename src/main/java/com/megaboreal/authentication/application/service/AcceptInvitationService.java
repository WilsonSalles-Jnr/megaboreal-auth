package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.MembershipType;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.AcceptInvitationUseCase;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AcceptInvitationService implements AcceptInvitationUseCase {

	private final IdentityContextService identityContextService;
	private final InvitationRepository invitationRepository;
	private final MatrizRepository matrizRepository;
	private final MembershipRepository membershipRepository;
	private final RoleRepository roleRepository;
	private final SecureTokenService secureTokenService;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public AcceptInvitationService(IdentityContextService identityContextService,
			InvitationRepository invitationRepository, MatrizRepository matrizRepository,
			MembershipRepository membershipRepository, RoleRepository roleRepository,
			SecureTokenService secureTokenService, AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.invitationRepository = invitationRepository;
		this.matrizRepository = matrizRepository;
		this.membershipRepository = membershipRepository;
		this.roleRepository = roleRepository;
		this.secureTokenService = secureTokenService;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public List<Membership> accept(String token) {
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

		Role role = invitation.getRoleId() != null
				? roleRepository.findById(invitation.getRoleId())
						.orElseThrow(() -> new DomainException(messages.get("error.role.not.found")))
				: null;

		List<Membership> memberships = new ArrayList<>();
		boolean anyActiveMatriz = false;
		for (UUID matrizId : invitation.getMatrizIds()) {
			Matriz matriz = matrizRepository.findById(matrizId)
					.orElseThrow(() -> new DomainException(messages.get("error.matriz.not.found")));
			if (matriz.getStatus() != EntityStatus.ACTIVE) {
				continue;
			}
			anyActiveMatriz = true;

			Optional<Membership> existing = membershipRepository
					.findByUserIdAndMatrizId(user.getId(), matriz.getId());
			Membership membership;
			if (existing.isPresent() && existing.get().getStatus() != MembershipStatus.REVOKED) {
				continue;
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
				membership.setMatriz(matriz);
				membership.setStatus(MembershipStatus.ACTIVE);
				membership.setMembershipType(MembershipType.MEMBER);
				membership.setInvitedBy(invitation.getInvitedBy());
				if (role != null) {
					membership.getRoles().add(role);
				}
			}
			memberships.add(membershipRepository.save(membership));
		}

		if (!anyActiveMatriz) {
			throw new DomainException(messages.get("error.matriz.inactive"));
		}

		invitation.setStatus(InvitationStatus.ACCEPTED);
		invitation.setAcceptedAt(Instant.now());
		invitationRepository.save(invitation);

		auditEvents.record("MEMBERSHIP_ACTIVATED", user.getId(), null, "SUCCESS",
				"{\"membershipIds\":" + memberships.stream().map(Membership::getId)
						.map(id -> "\"" + id + "\"").collect(Collectors.joining(",", "[", "]"))
						+ ",\"matrizIds\":" + invitation.getMatrizIds().stream()
						.map(id -> "\"" + id + "\"").collect(Collectors.joining(",", "[", "]")) + "}");
		return memberships;
	}
}
