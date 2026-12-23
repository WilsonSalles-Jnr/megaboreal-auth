package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.port.out.AuthorizationRepository;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class AuthorizationService {

	private final IdentityContextService identityContextService;
	private final MatrizRepository matrizRepository;
	private final OrganizationRepository organizationRepository;
	private final MembershipRepository membershipRepository;
	private final AuthorizationRepository authorizationRepository;

	public AuthorizationService(IdentityContextService identityContextService,
			MatrizRepository matrizRepository, OrganizationRepository organizationRepository,
			MembershipRepository membershipRepository, AuthorizationRepository authorizationRepository) {
		this.identityContextService = identityContextService;
		this.matrizRepository = matrizRepository;
		this.organizationRepository = organizationRepository;
		this.membershipRepository = membershipRepository;
		this.authorizationRepository = authorizationRepository;
	}

	public boolean hasPermission(Authentication authentication, String permissionCode, UUID matrizId) {
		return hasPermissionForUser(identityContextService.currentUser().getId(), permissionCode, matrizId);
	}

	public boolean hasPermissionForUser(UUID userId, String permissionCode, UUID matrizId) {
		boolean matrizActive = matrizRepository.findById(matrizId)
				.map(matriz -> matriz.getStatus() == EntityStatus.ACTIVE)
				.orElse(false);
		if (!matrizActive) {
			return false;
		}
		return membershipRepository
				.findByUserIdAndMatrizIdAndStatus(userId, matrizId, MembershipStatus.ACTIVE)
				.map(membership -> {
					Set<String> permissions = authorizationRepository.findPermissionCodes(membership.getId());
					return permissions.contains(permissionCode);
				})
				.orElse(false);
	}

	public boolean hasPermissionForOrganization(Authentication authentication, String permissionCode,
			UUID organizationId) {
		return hasPermissionForOrganizationForUser(
				identityContextService.currentUser().getId(), permissionCode, organizationId);
	}

	public boolean hasPermissionForOrganizationForUser(UUID userId, String permissionCode,
			UUID organizationId) {
		return organizationRepository.findById(organizationId)
				.filter(org -> org.getStatus() == EntityStatus.ACTIVE)
				.map(org -> hasScopedPermission(userId, permissionCode, org.getMatrizId(), organizationId))
				.orElse(false);
	}

	private boolean hasScopedPermission(UUID userId, String permissionCode, UUID matrizId,
			UUID organizationId) {
		if (!hasPermissionForUser(userId, permissionCode, matrizId)) {
			return false;
		}
		return membershipRepository.findByUserIdAndMatrizIdAndStatus(userId, matrizId,
				MembershipStatus.ACTIVE)
				.map(membership -> membership.getOrganizationScopeIds().isEmpty()
						|| membership.getOrganizationScopeIds().contains(organizationId))
				.orElse(false);
	}
}
