package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.exception.ForbiddenException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.EntitlementValueType;
import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.model.PlanEntitlement;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.model.SubscriptionStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.InviteMemberUseCase;
import com.megaboreal.authentication.domain.port.out.EmailSender;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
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

@Service
public class InviteMemberService implements InviteMemberUseCase {

	static final String DEFAULT_ROLE_CODE = "EMPLOYEE";
	static final String SEAT_ENTITLEMENT = "users.max_active";
	private static final Duration INVITATION_TTL = Duration.ofHours(72);
	private static final Set<SubscriptionStatus> INVITABLE_STATUSES =
			Set.of(SubscriptionStatus.TRIAL, SubscriptionStatus.ACTIVE);

	private final IdentityContextService identityContextService;
	private final AuthorizationService authorizationService;
	private final OrganizationRepository organizationRepository;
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
			AuthorizationService authorizationService, OrganizationRepository organizationRepository,
			SubscriptionRepository subscriptionRepository, PlanEntitlementRepository planEntitlementRepository,
			MembershipRepository membershipRepository, InvitationRepository invitationRepository,
			RoleRepository roleRepository, SecureTokenService secureTokenService, EmailSender emailSender,
			AuditEvents auditEvents, Messages messages,
			@Value("${app.security.invitation-base-url}") String invitationBaseUrl) {
		this.identityContextService = identityContextService;
		this.authorizationService = authorizationService;
		this.organizationRepository = organizationRepository;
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
	public Invitation invite(UUID organizationId, String email, String roleCode) {
		User actor = identityContextService.currentUser();
		if (!authorizationService.hasPermissionForUser(actor.getId(), "members:invite", organizationId)) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}

		Organization organization = organizationRepository.findById(organizationId)
				.orElseThrow(() -> new DomainException(messages.get("error.organization.not.found")));
		if (organization.getStatus() != EntityStatus.ACTIVE) {
			throw new DomainException(messages.get("error.organization.inactive"));
		}

		Subscription subscription = subscriptionRepository.findByOrganizationIdForUpdate(organizationId)
				.orElseThrow(() -> new DomainException(messages.get("error.subscription.not.found")));
		if (!INVITABLE_STATUSES.contains(subscription.getStatus())) {
			throw new DomainException(messages.get("error.subscription.inactive"));
		}

		int maxSeats = seatLimit(subscription);
		Instant now = Instant.now();
		long seatsInUse = membershipRepository.countByOrganizationIdAndStatus(organizationId,
				MembershipStatus.ACTIVE)
				+ invitationRepository.countByOrganizationIdAndStatusAndExpiresAtAfter(organizationId,
						InvitationStatus.PENDING, now);
		if (seatsInUse >= maxSeats) {
			throw new DomainException(messages.get("error.plan.user.limit"));
		}

		String resolvedRoleCode = roleCode != null && !roleCode.isBlank() ? roleCode : DEFAULT_ROLE_CODE;
		Role role = roleRepository.findByCode(resolvedRoleCode)
				.orElseThrow(() -> new DomainException(messages.get("error.role.not.found")));

		String normalizedEmail = email.trim().toLowerCase();
		String token = secureTokenService.generate();

		Invitation invitation = new Invitation();
		invitation.setOrganizationId(organizationId);
		invitation.setEmail(normalizedEmail);
		invitation.setRoleId(role.getId());
		invitation.setTokenHash(secureTokenService.hash(token));
		invitation.setStatus(InvitationStatus.PENDING);
		invitation.setExpiresAt(now.plus(INVITATION_TTL));
		invitation.setInvitedBy(actor.getId());
		invitation = invitationRepository.save(invitation);

		String acceptUrl = invitationBaseUrl + "/invite?token=" + token;
		emailSender.enviar(normalizedEmail,
				messages.get("email.invitation.subject"),
				messages.get("email.invitation.body", organization.getDisplayName(), acceptUrl));

		auditEvents.record("INVITATION_SENT", actor.getId(), organizationId, "SUCCESS",
				"{\"roleCode\":\"" + resolvedRoleCode + "\"}");
		return invitation;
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
