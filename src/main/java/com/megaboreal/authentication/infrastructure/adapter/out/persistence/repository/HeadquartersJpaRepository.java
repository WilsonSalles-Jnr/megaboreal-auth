package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.HeadquartersEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HeadquartersJpaRepository extends JpaRepository<HeadquartersEntity, Long> {

	Optional<HeadquartersEntity> findByCnpj(String cnpj);
}
