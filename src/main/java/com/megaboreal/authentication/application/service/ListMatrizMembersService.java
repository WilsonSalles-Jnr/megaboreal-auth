package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.port.in.ListMatrizMembersUseCase;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListMatrizMembersService implements ListMatrizMembersUseCase {

	private final MembershipRepository membershipRepository;

	public ListMatrizMembersService(MembershipRepository membershipRepository) {
		this.membershipRepository = membershipRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> list(UUID matrizId) {
		return membershipRepository.findByMatrizId(matrizId);
	}
}
