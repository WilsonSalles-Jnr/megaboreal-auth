package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.IdentityProfile;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.in.GetIdentityProfileUseCase;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetIdentityProfileService implements GetIdentityProfileUseCase {

	private final IdentityContextService identityContextService;
	private final MembershipRepository membershipRepository;

	public GetIdentityProfileService(IdentityContextService identityContextService,
			MembershipRepository membershipRepository) {
		this.identityContextService = identityContextService;
		this.membershipRepository = membershipRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public IdentityProfile me() {
		User user = identityContextService.currentUser();
		List<Membership> memberships = membershipRepository
				.findByUserIdAndStatus(user.getId(), MembershipStatus.ACTIVE);
		return new IdentityProfile(user, memberships);
	}
}
