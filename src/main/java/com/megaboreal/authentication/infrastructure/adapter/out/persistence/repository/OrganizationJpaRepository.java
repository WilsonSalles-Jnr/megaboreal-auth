package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.OrganizationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrganizationJpaRepository extends JpaRepository<OrganizationEntity, UUID> {

	boolean existsByTaxId(String taxId);

	List<OrganizationEntity> findByMatriz_Id(UUID matrizId);

	List<OrganizationEntity> findByMatriz_IdIn(List<UUID> matrizIds);

	long countByMatriz_Id(UUID matrizId);
}
