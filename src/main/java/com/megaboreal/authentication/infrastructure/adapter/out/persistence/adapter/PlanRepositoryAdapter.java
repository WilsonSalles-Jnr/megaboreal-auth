package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Plan;
import com.megaboreal.authentication.domain.port.out.PlanRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.PlanJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class PlanRepositoryAdapter implements PlanRepository {

	private final PlanJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public PlanRepositoryAdapter(PlanJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Plan> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Plan> findByCode(String code) {
		return jpaRepository.findByCode(code).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Plan> findAll() {
		return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
	}
}
