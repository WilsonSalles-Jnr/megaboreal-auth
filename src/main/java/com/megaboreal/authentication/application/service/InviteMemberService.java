package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.exception.ForbiddenException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.EntitlementValueType;
import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.PlanEntitlement;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.model.SubscriptionStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.InviteMemberUseCase;
import com.megaboreal.authentication.domain.port.out.EmailSender;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PlanEntitlementRepository;
import com.megaboreal.authentication.domain.port.out.RoleRepository;
import com.megaboreal.authentication.domain.port.out.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InviteMemberService implements InviteMemberUseCase {

	static final String DEFAULT_ROLE_CODE = "EMPLOYEE";
	static final String SEAT_ENTITLEMENT = "users.max_active";
	private static final Duration INVITATION_TTL = Duration.ofHours(72);
	private static final Set<SubscriptionStatus> INVITABLE_STATUSES =
			Set.of(SubscriptionStatus.TRIAL, SubscriptionStatus.ACTIVE);

	private final IdentityContextService identityContextService;
	private final AuthorizationService authorizationService;
	private final MatrizRepository matrizRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final PlanEntitlementRepository planEntitlementRepository;
	private final MembershipRepository membershipRepository;
	private final InvitationRepository invitationRepository;
	private final RoleRepository roleRepository;
	private final SecureTokenService secureTokenService;
	private final EmailSender emailSender;
	private final AuditEvents auditEvents;
	private final Messages messages;
	private final String invitationBaseUrl;

	public InviteMemberService(IdentityContextService identityContextService,
			AuthorizationService authorizationService, MatrizRepository matrizRepository,
			SubscriptionRepository subscriptionRepository, PlanEntitlementRepository planEntitlementRepository,
			MembershipRepository membershipRepository, InvitationRepository invitationRepository,
			RoleRepository roleRepository, SecureTokenService secureTokenService, EmailSender emailSender,
			AuditEvents auditEvents, Messages messages,
			@Value("${app.security.invitation-base-url}") String invitationBaseUrl) {
		this.identityContextService = identityContextService;
		this.authorizationService = authorizationService;
		this.matrizRepository = matrizRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.planEntitlementRepository = planEntitlementRepository;
		this.membershipRepository = membershipRepository;
		this.invitationRepository = invitationRepository;
		this.roleRepository = roleRepository;
		this.secureTokenService = secureTokenService;
		this.emailSender = emailSender;
		this.auditEvents = auditEvents;
		this.messages = messages;
		this.invitationBaseUrl = invitationBaseUrl;
	}

	@Override
	@Transactional
	public Invitation invite(String email, String roleCode, List<UUID> matrizIds) {
		User actor = identityContextService.currentUser();

		List<UUID> permittedMatrizIds = matrizIds.stream().distinct()
				.filter(id -> authorizationService.hasPermissionForUser(actor.getId(),
						"members:invite", id))
				.toList();
		if (permittedMatrizIds.isEmpty()) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}

		String resolvedRoleCode = roleCode != null && !roleCode.isBlank() ? roleCode : DEFAULT_ROLE_CODE;
		Role role = roleRepository.findByCode(resolvedRoleCode)
				.orElseThrow(() -> new DomainException(messages.get("error.role.not.found")));

		Instant now = Instant.now();
		List<Matriz> matrizes = permittedMatrizIds.stream()
				.map(this::validateInvitableMatriz)
				.toList();

		String normalizedEmail = email.trim().toLowerCase();
		String token = secureTokenService.generate();

		Invitation invitation = new Invitation();
		invitation.setMatrizIds(permittedMatrizIds);
		invitation.setEmail(normalizedEmail);
		invitation.setRoleId(role.getId());
		invitation.setRoleCode(resolvedRoleCode);
		invitation.setTokenHash(secureTokenService.hash(token));
		invitation.setStatus(InvitationStatus.PENDING);
		invitation.setExpiresAt(now.plus(INVITATION_TTL));
		invitation.setInvitedBy(actor.getId());
		invitation = invitationRepository.save(invitation);

		String matrizNames = matrizes.stream().map(Matriz::getName)
				.collect(Collectors.joining(", "));
		String acceptUrl = invitationBaseUrl + "/invite?token=" + token;
		emailSender.enviar(normalizedEmail,
				messages.get("email.invitation.subject"),
				messages.get("email.invitation.body", matrizNames, acceptUrl));

		auditEvents.record("INVITATION_SENT", actor.getId(), null, "SUCCESS",
				"{\"matrizIds\":" + toJsonArray(permittedMatrizIds)
						+ ",\"roleCode\":\"" + resolvedRoleCode + "\"}");
		return invitation;
	}

	private Matriz validateInvitableMatriz(UUID matrizId) {
		Matriz matriz = matrizRepository.findById(matrizId)
				.orElseThrow(() -> new DomainException(messages.get("error.matriz.not.found")));
		if (matriz.getStatus() != EntityStatus.ACTIVE) {
			throw new DomainException(messages.get("error.matriz.inactive"));
		}

		Subscription subscription = subscriptionRepository.findByMatrizIdForUpdate(matrizId)
				.orElseThrow(() -> new DomainException(messages.get("error.subscription.not.found")));
		if (!INVITABLE_STATUSES.contains(subscription.getStatus())) {
			throw new DomainException(messages.get("error.subscription.inactive"));
		}

		int maxSeats = seatLimit(subscription);
		Instant now = Instant.now();
		long seatsInUse = membershipRepository.countByMatrizIdAndStatus(matrizId,
				MembershipStatus.ACTIVE)
				+ invitationRepository.countByMatrizIdAndStatusAndExpiresAtAfter(matrizId,
						InvitationStatus.PENDING, now);
		if (seatsInUse >= maxSeats) {
			throw new DomainException(messages.get("error.plan.user.limit"));
		}
		return matriz;
	}

	private static String toJsonArray(List<UUID> ids) {
		return ids.stream().map(id -> "\"" + id + "\"")
				.collect(Collectors.joining(",", "[", "]"));
	}

	private int seatLimit(Subscription subscription) {
		List<PlanEntitlement> entitlements = planEntitlementRepository
				.findByPlanVersionId(subscription.getPlanVersionId());
		return entitlements.stream()
				.filter(e -> SEAT_ENTITLEMENT.equals(e.getEntitlementKey()))
				.filter(e -> e.getValueType() == EntitlementValueType.INTEGER)
				.findFirst()
				.map(e -> Integer.parseInt(e.getValue()))
				.orElseThrow(() -> new DomainException(messages.get("error.entitlement.not.found")));
	}
}
