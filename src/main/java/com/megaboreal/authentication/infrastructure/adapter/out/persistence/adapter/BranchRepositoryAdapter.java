package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Branch;
import com.megaboreal.authentication.domain.port.out.BranchRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.BranchJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class BranchRepositoryAdapter implements BranchRepository {

	private final BranchJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public BranchRepositoryAdapter(BranchJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Branch> findByOrganizationId(UUID organizationId) {
		return jpaRepository.findByOrganizationId(organizationId).stream().map(mapper::toDomain).toList();
	}
}
