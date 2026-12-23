package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.OrganizationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class OrganizationRepositoryAdapter implements OrganizationRepository {

	private final OrganizationJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public OrganizationRepositoryAdapter(OrganizationJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Organization> findById(UUID id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Organization> findByMatrizId(UUID matrizId) {
		return jpaRepository.findByMatriz_Id(matrizId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Organization> findByMatrizIdIn(List<UUID> matrizIds) {
		return jpaRepository.findByMatriz_IdIn(matrizIds).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByTaxId(String taxId) {
		return jpaRepository.existsByTaxId(taxId);
	}

	@Override
	@Transactional(readOnly = true)
	public long countByMatrizId(UUID matrizId) {
		return jpaRepository.countByMatriz_Id(matrizId);
	}

	@Override
	@Transactional
	public Organization save(Organization organization) {
		return mapper.toDomain(jpaRepository.saveAndFlush(mapper.toEntity(organization)));
	}
}
