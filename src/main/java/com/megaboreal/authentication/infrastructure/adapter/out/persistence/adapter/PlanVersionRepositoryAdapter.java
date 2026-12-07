package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.PlanVersion;
import com.megaboreal.authentication.domain.model.PlanVersionStatus;
import com.megaboreal.authentication.domain.port.out.PlanVersionRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.PlanVersionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class PlanVersionRepositoryAdapter implements PlanVersionRepository {

	private final PlanVersionJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public PlanVersionRepositoryAdapter(PlanVersionJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<PlanVersion> findByPlanCodeAndStatus(String planCode, PlanVersionStatus status) {
		return jpaRepository.findByPlan_CodeAndStatus(planCode, status).map(mapper::toDomain);
	}
}
