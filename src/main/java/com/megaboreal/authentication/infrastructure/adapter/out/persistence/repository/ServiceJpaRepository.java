package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceJpaRepository extends JpaRepository<ServiceEntity, Long> {

	List<ServiceEntity> findByCompanyIdAndActiveTrue(Long companyId);
}
