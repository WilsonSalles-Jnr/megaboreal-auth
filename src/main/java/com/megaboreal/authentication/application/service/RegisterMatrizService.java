package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.MembershipType;
import com.megaboreal.authentication.domain.model.PlanVersion;
import com.megaboreal.authentication.domain.model.PlanVersionStatus;
import com.megaboreal.authentication.domain.model.RegisterMatrizCommand;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.model.SubscriptionStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.RegisterMatrizUseCase;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.PlanVersionRepository;
import com.megaboreal.authentication.domain.port.out.RoleRepository;
import com.megaboreal.authentication.domain.port.out.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class RegisterMatrizService implements RegisterMatrizUseCase {

	static final String OWNER_ROLE_CODE = "OWNER";
	private static final int TRIAL_DAYS = 14;

	private final IdentityContextService identityContextService;
	private final MatrizRepository matrizRepository;
	private final PlanVersionRepository planVersionRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final MembershipRepository membershipRepository;
	private final RoleRepository roleRepository;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public RegisterMatrizService(IdentityContextService identityContextService,
			MatrizRepository matrizRepository, PlanVersionRepository planVersionRepository,
			SubscriptionRepository subscriptionRepository, MembershipRepository membershipRepository,
			RoleRepository roleRepository, AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.matrizRepository = matrizRepository;
		this.planVersionRepository = planVersionRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.membershipRepository = membershipRepository;
		this.roleRepository = roleRepository;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Matriz register(RegisterMatrizCommand command) {
		User owner = identityContextService.currentUser();

		String name = command.name().trim();
		if (!Matriz.isValidName(name)) {
			throw new DomainException(messages.get("error.matriz.invalid.name"));
		}
		if (matrizRepository.existsByName(name)) {
			throw new DomainException(messages.get("error.matriz.already.exists"));
		}

		PlanVersion planVersion = planVersionRepository
				.findByPlanCodeAndStatus(command.planCode(), PlanVersionStatus.ACTIVE)
				.orElseThrow(() -> new DomainException(messages.get("error.plan.not.found")));

		Matriz matriz = new Matriz();
		matriz.setName(name);
		matriz.setStatus(EntityStatus.ACTIVE);
		matriz = matrizRepository.save(matriz);

		Instant now = Instant.now();
		Subscription subscription = new Subscription();
		subscription.setMatrizId(matriz.getId());
		subscription.setPlanVersionId(planVersion.getId());
		subscription.setStatus(SubscriptionStatus.TRIAL);
		subscription.setCurrentPeriodStart(now);
		subscription.setCurrentPeriodEnd(now.plus(TRIAL_DAYS, ChronoUnit.DAYS));
		subscriptionRepository.save(subscription);

		Role ownerRole = roleRepository.findByCode(OWNER_ROLE_CODE)
				.orElseThrow(() -> new DomainException(messages.get("error.role.not.found")));

		Membership membership = new Membership();
		membership.setUser(owner);
		membership.setMatriz(matriz);
		membership.setStatus(MembershipStatus.ACTIVE);
		membership.setMembershipType(MembershipType.OWNER);
		membership.setInvitedBy(owner.getId());
		membership.getRoles().add(ownerRole);
		membershipRepository.save(membership);

		auditEvents.record("MATRIZ_CREATED", owner.getId(), null, "SUCCESS",
				"{\"matrizId\":\"" + matriz.getId() + "\",\"planCode\":\"" + command.planCode() + "\"}");
		return matriz;
	}
}
