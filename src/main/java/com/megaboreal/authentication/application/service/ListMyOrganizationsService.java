package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.port.in.ListMyOrganizationsUseCase;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListMyOrganizationsService implements ListMyOrganizationsUseCase {

	private final IdentityContextService identityContextService;
	private final MembershipRepository membershipRepository;

	public ListMyOrganizationsService(IdentityContextService identityContextService,
			MembershipRepository membershipRepository) {
		this.identityContextService = identityContextService;
		this.membershipRepository = membershipRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> list() {
		return membershipRepository.findByUserIdAndStatus(
				identityContextService.currentUser().getId(), MembershipStatus.ACTIVE);
	}
}
