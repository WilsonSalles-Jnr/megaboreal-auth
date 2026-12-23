package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.port.in.ListMyOrganizationsUseCase;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ListMyOrganizationsService implements ListMyOrganizationsUseCase {

	private final IdentityContextService identityContextService;
	private final MembershipRepository membershipRepository;
	private final OrganizationRepository organizationRepository;

	public ListMyOrganizationsService(IdentityContextService identityContextService,
			MembershipRepository membershipRepository, OrganizationRepository organizationRepository) {
		this.identityContextService = identityContextService;
		this.membershipRepository = membershipRepository;
		this.organizationRepository = organizationRepository;
	}

	@Override
	@Transactional
	public List<Organization> list() {
		UUID userId = identityContextService.currentUser().getId();
		List<Membership> memberships = membershipRepository.findByUserIdAndStatus(userId,
				MembershipStatus.ACTIVE);
		if (memberships.isEmpty()) {
			return List.of();
		}

		Map<UUID, Membership> membershipByMatriz = memberships.stream()
				.collect(Collectors.toMap(m -> m.getMatriz().getId(), Function.identity()));
		List<UUID> matrizIds = memberships.stream()
				.map(m -> m.getMatriz().getId()).distinct().toList();

		return organizationRepository.findByMatrizIdIn(matrizIds).stream()
				.filter(org -> isAllowed(org, membershipByMatriz.get(org.getMatrizId())))
				.toList();
	}

	private boolean isAllowed(Organization organization, Membership membership) {
		return membership == null || membership.getOrganizationScopeIds().isEmpty()
				|| membership.getOrganizationScopeIds().contains(organization.getId());
	}
}
