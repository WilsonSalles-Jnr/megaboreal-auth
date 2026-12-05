package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Product;
import com.megaboreal.authentication.domain.port.out.ProductRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.ProductJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

	private final ProductJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public ProductRepositoryAdapter(ProductJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Product> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Product> findActiveByCompanyId(Long companyId) {
		return jpaRepository.findByCompanyIdAndActiveTrue(companyId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional
	public Product save(Product product) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(product)));
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		jpaRepository.deleteById(id);
	}
}
