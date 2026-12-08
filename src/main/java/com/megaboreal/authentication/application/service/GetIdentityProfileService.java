package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.IdentityProfile;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.GetIdentityProfileUseCase;
import com.megaboreal.authentication.domain.port.out.AuthorizationRepository;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GetIdentityProfileService implements GetIdentityProfileUseCase {

	private final IdentityContextService identityContextService;
	private final MembershipRepository membershipRepository;
	private final AuthorizationRepository authorizationRepository;

	public GetIdentityProfileService(IdentityContextService identityContextService,
			MembershipRepository membershipRepository, AuthorizationRepository authorizationRepository) {
		this.identityContextService = identityContextService;
		this.membershipRepository = membershipRepository;
		this.authorizationRepository = authorizationRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public IdentityProfile me() {
		User user = identityContextService.currentUser();
		List<Membership> memberships = membershipRepository
				.findByUserIdAndStatus(user.getId(), MembershipStatus.ACTIVE);
		Map<UUID, Set<String>> permissionsByMembershipId = memberships.stream()
				.collect(Collectors.toMap(Membership::getId,
						membership -> authorizationRepository.findPermissionCodes(membership.getId())));
		return new IdentityProfile(user, memberships, permissionsByMembershipId);
	}
}
