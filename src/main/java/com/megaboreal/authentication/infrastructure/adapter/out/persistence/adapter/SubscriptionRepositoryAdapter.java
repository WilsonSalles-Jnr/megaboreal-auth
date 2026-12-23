package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.port.out.SubscriptionRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.SubscriptionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class SubscriptionRepositoryAdapter implements SubscriptionRepository {

	private final SubscriptionJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public SubscriptionRepositoryAdapter(SubscriptionJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Subscription> findByMatrizId(UUID matrizId) {
		return jpaRepository.findByMatriz_Id(matrizId).map(mapper::toDomain);
	}

	@Override
	@Transactional
	public Optional<Subscription> findByMatrizIdForUpdate(UUID matrizId) {
		return jpaRepository.findByMatriz_IdForUpdate(matrizId).map(mapper::toDomain);
	}

	@Override
	@Transactional
	public Subscription save(Subscription subscription) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(subscription)));
	}
}
