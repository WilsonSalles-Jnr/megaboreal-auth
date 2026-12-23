package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.MatrizEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MatrizJpaRepository extends JpaRepository<MatrizEntity, UUID> {

	boolean existsByName(String name);
}
