package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.MembershipType;
import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.model.PlanVersion;
import com.megaboreal.authentication.domain.model.PlanVersionStatus;
import com.megaboreal.authentication.domain.model.RegisterOrganizationCommand;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.model.SubscriptionStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.RegisterOrganizationUseCase;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import com.megaboreal.authentication.domain.port.out.PlanVersionRepository;
import com.megaboreal.authentication.domain.port.out.RoleRepository;
import com.megaboreal.authentication.domain.port.out.SubscriptionRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class RegisterOrganizationService implements RegisterOrganizationUseCase {

	static final String OWNER_ROLE_CODE = "OWNER";
	private static final int TRIAL_DAYS = 14;

	private final IdentityContextService identityContextService;
	private final OrganizationRepository organizationRepository;
	private final PlanVersionRepository planVersionRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final MembershipRepository membershipRepository;
	private final RoleRepository roleRepository;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public RegisterOrganizationService(IdentityContextService identityContextService,
			OrganizationRepository organizationRepository, PlanVersionRepository planVersionRepository,
			SubscriptionRepository subscriptionRepository, MembershipRepository membershipRepository,
			RoleRepository roleRepository, AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.organizationRepository = organizationRepository;
		this.planVersionRepository = planVersionRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.membershipRepository = membershipRepository;
		this.roleRepository = roleRepository;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Organization register(RegisterOrganizationCommand command) {
		User owner = identityContextService.currentUser();

		PlanVersion planVersion = planVersionRepository
				.findByPlanCodeAndStatus(command.planCode(), PlanVersionStatus.ACTIVE)
				.orElseThrow(() -> new DomainException(messages.get("error.plan.not.found")));

		String taxId = normalizeTaxId(command.taxId());
		if (taxId != null && organizationRepository.existsByTaxId(taxId)) {
			throw new DomainException(messages.get("error.document.already.registered"));
		}

		Organization organization = new Organization();
		organization.setLegalName(command.legalName());
		organization.setDisplayName(command.displayName() != null && !command.displayName().isBlank()
				? command.displayName() : command.legalName());
		organization.setTaxId(taxId);
		organization.setStatus(EntityStatus.ACTIVE);
		organization = organizationRepository.save(organization);

		Instant now = Instant.now();
		Subscription subscription = new Subscription();
		subscription.setOrganizationId(organization.getId());
		subscription.setPlanVersionId(planVersion.getId());
		subscription.setStatus(SubscriptionStatus.TRIAL);
		subscription.setCurrentPeriodStart(now);
		subscription.setCurrentPeriodEnd(now.plus(TRIAL_DAYS, ChronoUnit.DAYS));
		subscriptionRepository.save(subscription);

		Role ownerRole = roleRepository.findByCode(OWNER_ROLE_CODE)
				.orElseThrow(() -> new DomainException(messages.get("error.role.not.found")));

		Membership membership = new Membership();
		membership.setUser(owner);
		membership.setOrganization(organization);
		membership.setStatus(MembershipStatus.ACTIVE);
		membership.setMembershipType(MembershipType.OWNER);
		membership.setInvitedBy(owner.getId());
		membership.getRoles().add(ownerRole);
		membershipRepository.save(membership);

		auditEvents.record("ORGANIZATION_CREATED", owner.getId(), organization.getId(), "SUCCESS",
				"{\"planCode\":\"" + command.planCode() + "\"}");
		return organization;
	}

	private String normalizeTaxId(String taxId) {
		if (taxId == null) {
			return null;
		}
		String digits = taxId.replaceAll("\\D", "");
		return digits.isEmpty() ? null : digits;
	}
}
