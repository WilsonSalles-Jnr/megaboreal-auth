package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.port.in.ListOrganizationMembersUseCase;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListOrganizationMembersService implements ListOrganizationMembersUseCase {

	private final MembershipRepository membershipRepository;

	public ListOrganizationMembersService(MembershipRepository membershipRepository) {
		this.membershipRepository = membershipRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> list(UUID organizationId) {
		return membershipRepository.findByOrganizationId(organizationId);
	}
}
