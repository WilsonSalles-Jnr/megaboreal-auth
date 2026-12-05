package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Headquarters;
import com.megaboreal.authentication.domain.port.out.HeadquartersRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.HeadquartersJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class HeadquartersRepositoryAdapter implements HeadquartersRepository {

	private final HeadquartersJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public HeadquartersRepositoryAdapter(HeadquartersJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Headquarters> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Headquarters> findByCnpj(String cnpj) {
		return jpaRepository.findByCnpj(cnpj).map(mapper::toDomain);
	}

	@Override
	@Transactional
	public Headquarters save(Headquarters headquarters) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(headquarters)));
	}
}
