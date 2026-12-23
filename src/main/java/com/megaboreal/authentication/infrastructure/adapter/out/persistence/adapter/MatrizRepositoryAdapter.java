package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.MatrizJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class MatrizRepositoryAdapter implements MatrizRepository {

	private final MatrizJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public MatrizRepositoryAdapter(MatrizJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Matriz> findById(UUID id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByName(String name) {
		return jpaRepository.existsByName(name);
	}

	@Override
	@Transactional
	public Matriz save(Matriz matriz) {
		return mapper.toDomain(jpaRepository.saveAndFlush(mapper.toEntity(matriz)));
	}
}
