package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.PlanEntitlement;
import com.megaboreal.authentication.domain.port.out.PlanEntitlementRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.PlanEntitlementJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class PlanEntitlementRepositoryAdapter implements PlanEntitlementRepository {

	private final PlanEntitlementJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public PlanEntitlementRepositoryAdapter(PlanEntitlementJpaRepository jpaRepository,
			PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public List<PlanEntitlement> findByPlanVersionId(UUID planVersionId) {
		return jpaRepository.findByPlanVersionId(planVersionId).stream().map(mapper::toDomain).toList();
	}
}
