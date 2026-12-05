package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

	Optional<UserEntity> findByEmail(String email);

	List<UserEntity> findByCompanyId(Long companyId);

	List<UserEntity> findByHeadquartersId(Long headquartersId);

	long countByHeadquartersId(Long headquartersId);
}
