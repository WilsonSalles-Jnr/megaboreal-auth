package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Service;
import com.megaboreal.authentication.domain.port.out.ServiceRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.ServiceJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class ServiceRepositoryAdapter implements ServiceRepository {

	private final ServiceJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public ServiceRepositoryAdapter(ServiceJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Service> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Service> findActiveByCompanyId(Long companyId) {
		return jpaRepository.findByCompanyIdAndActiveTrue(companyId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional
	public Service save(Service service) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(service)));
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		jpaRepository.deleteById(id);
	}
}
