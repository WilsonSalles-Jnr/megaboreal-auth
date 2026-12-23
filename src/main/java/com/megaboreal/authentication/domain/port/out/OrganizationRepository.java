package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Organization;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository {

	Optional<Organization> findById(UUID id);

	List<Organization> findByMatrizId(UUID matrizId);

	List<Organization> findByMatrizIdIn(List<UUID> matrizIds);

	boolean existsByTaxId(String taxId);

	long countByMatrizId(UUID matrizId);

	Organization save(Organization organization);
}
