package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Organization;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository {

	Optional<Organization> findById(UUID id);

	boolean existsByTaxId(String taxId);

	Organization save(Organization organization);
}
