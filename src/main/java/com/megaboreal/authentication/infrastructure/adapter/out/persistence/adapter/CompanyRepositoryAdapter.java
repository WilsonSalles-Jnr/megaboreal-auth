package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Company;
import com.megaboreal.authentication.domain.port.out.CompanyRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.CompanyJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class CompanyRepositoryAdapter implements CompanyRepository {

	private final CompanyJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public CompanyRepositoryAdapter(CompanyJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Company> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Company> findByCnpj(String cnpj) {
		return jpaRepository.findByCnpj(cnpj).map(mapper::toDomain);
	}

	@Override
	@Transactional
	public Company save(Company company) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(company)));
	}
}
