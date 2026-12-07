package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Branch;

import java.util.List;
import java.util.UUID;

public interface BranchRepository {

	List<Branch> findByOrganizationId(UUID organizationId);
}
