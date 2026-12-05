package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Service;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository {

	Optional<Service> findById(Long id);

	List<Service> findActiveByCompanyId(Long companyId);

	Service save(Service service);

	void deleteById(Long id);
}
