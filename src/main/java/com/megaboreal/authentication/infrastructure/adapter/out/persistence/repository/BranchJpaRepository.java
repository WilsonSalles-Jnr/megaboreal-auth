package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BranchJpaRepository extends JpaRepository<BranchEntity, UUID> {

	List<BranchEntity> findByOrganizationId(UUID organizationId);
}
