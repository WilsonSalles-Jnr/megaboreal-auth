package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.port.out.AuthorizationRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class AuthorizationService {

	private final IdentityContextService identityContextService;
	private final OrganizationRepository organizationRepository;
	private final MembershipRepository membershipRepository;
	private final AuthorizationRepository authorizationRepository;

	public AuthorizationService(IdentityContextService identityContextService,
			OrganizationRepository organizationRepository, MembershipRepository membershipRepository,
			AuthorizationRepository authorizationRepository) {
		this.identityContextService = identityContextService;
		this.organizationRepository = organizationRepository;
		this.membershipRepository = membershipRepository;
		this.authorizationRepository = authorizationRepository;
	}

	public boolean hasPermission(Authentication authentication, String permissionCode, UUID organizationId) {
		return hasPermissionForUser(identityContextService.currentUser().getId(), permissionCode, organizationId);
	}

	public boolean hasPermissionForUser(UUID userId, String permissionCode, UUID organizationId) {
		boolean organizationActive = organizationRepository.findById(organizationId)
				.map(org -> org.getStatus() == EntityStatus.ACTIVE)
				.orElse(false);
		if (!organizationActive) {
			return false;
		}
		return membershipRepository
				.findByUserIdAndOrganizationIdAndStatus(userId, organizationId, MembershipStatus.ACTIVE)
				.map(membership -> {
					Set<String> permissions = authorizationRepository.findPermissionCodes(membership.getId());
					return permissions.contains(permissionCode);
				})
				.orElse(false);
	}
}
