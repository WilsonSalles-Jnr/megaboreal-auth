package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.EntitlementValueType;
import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.model.PlanEntitlement;
import com.megaboreal.authentication.domain.model.RegisterOrganizationCommand;
import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.model.SubscriptionStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.RegisterOrganizationUseCase;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import com.megaboreal.authentication.domain.port.out.PlanEntitlementRepository;
import com.megaboreal.authentication.domain.port.out.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class RegisterOrganizationService implements RegisterOrganizationUseCase {

	static final String ORGANIZATION_LIMIT_ENTITLEMENT = "organizations.max_active";
	private static final Pattern TAX_ID_PATTERN = Pattern.compile("^[A-Z0-9]{12}\\d{2}$");
	private static final Set<SubscriptionStatus> ACTIVE_SUBSCRIPTION_STATUSES =
			Set.of(SubscriptionStatus.TRIAL, SubscriptionStatus.ACTIVE);

	private final IdentityContextService identityContextService;
	private final MatrizRepository matrizRepository;
	private final OrganizationRepository organizationRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final PlanEntitlementRepository planEntitlementRepository;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public RegisterOrganizationService(IdentityContextService identityContextService,
			MatrizRepository matrizRepository, OrganizationRepository organizationRepository,
			SubscriptionRepository subscriptionRepository, PlanEntitlementRepository planEntitlementRepository,
			AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.matrizRepository = matrizRepository;
		this.organizationRepository = organizationRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.planEntitlementRepository = planEntitlementRepository;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Organization register(RegisterOrganizationCommand command) {
		User actor = identityContextService.currentUser();

		Matriz matriz = matrizRepository.findById(command.matrizId())
				.orElseThrow(() -> new DomainException(messages.get("error.matriz.not.found")));
		if (matriz.getStatus() != EntityStatus.ACTIVE) {
			throw new DomainException(messages.get("error.matriz.inactive"));
		}

		Subscription subscription = subscriptionRepository.findByMatrizIdForUpdate(command.matrizId())
				.orElseThrow(() -> new DomainException(messages.get("error.subscription.not.found")));
		if (!ACTIVE_SUBSCRIPTION_STATUSES.contains(subscription.getStatus())) {
			throw new DomainException(messages.get("error.subscription.inactive"));
		}

		long organizationsCount = organizationRepository.countByMatrizId(command.matrizId());
		if (organizationsCount >= organizationLimit(subscription)) {
			throw new DomainException(messages.get("error.plan.organization.limit"));
		}

		String taxId = normalizeTaxId(command.taxId());
		if (taxId != null && organizationRepository.existsByTaxId(taxId)) {
			throw new DomainException(messages.get("error.document.already.registered"));
		}

		Organization organization = new Organization();
		organization.setMatrizId(command.matrizId());
		organization.setLegalName(command.legalName());
		organization.setDisplayName(command.displayName() != null && !command.displayName().isBlank()
				? command.displayName() : command.legalName());
		organization.setTaxId(taxId);
		organization.setStatus(EntityStatus.ACTIVE);
		organization = organizationRepository.save(organization);

		auditEvents.record("ORGANIZATION_CREATED", actor.getId(), organization.getId(), "SUCCESS",
				"{\"matrizId\":\"" + command.matrizId() + "\"}");
		return organization;
	}

	private int organizationLimit(Subscription subscription) {
		List<PlanEntitlement> entitlements = planEntitlementRepository
				.findByPlanVersionId(subscription.getPlanVersionId());
		return entitlements.stream()
				.filter(e -> ORGANIZATION_LIMIT_ENTITLEMENT.equals(e.getEntitlementKey()))
				.filter(e -> e.getValueType() == EntitlementValueType.INTEGER)
				.findFirst()
				.map(e -> Integer.parseInt(e.getValue()))
				.orElseThrow(() -> new DomainException(messages.get("error.entitlement.not.found")));
	}

	private String normalizeTaxId(String taxId) {
		if (taxId == null) {
			return null;
		}
		String normalized = taxId.toUpperCase().replaceAll("[^A-Z0-9]", "");
		if (normalized.isEmpty()) {
			return null;
		}
		if (!TAX_ID_PATTERN.matcher(normalized).matches()) {
			throw new DomainException(messages.get("error.document.invalid"));
		}
		return normalized;
	}
}
