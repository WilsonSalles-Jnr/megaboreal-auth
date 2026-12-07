package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.port.out.AuthorizationRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.AuthorizationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Component
public class AuthorizationRepositoryAdapter implements AuthorizationRepository {

	private final AuthorizationJpaRepository jpaRepository;

	public AuthorizationRepositoryAdapter(AuthorizationJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public Set<String> findPermissionCodes(UUID membershipId) {
		return jpaRepository.findPermissionCodes(membershipId);
	}
}
