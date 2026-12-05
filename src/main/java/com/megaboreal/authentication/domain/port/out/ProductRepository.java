package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

	Optional<Product> findById(Long id);

	List<Product> findActiveByCompanyId(Long companyId);

	Product save(Product product);

	void deleteById(Long id);
}
