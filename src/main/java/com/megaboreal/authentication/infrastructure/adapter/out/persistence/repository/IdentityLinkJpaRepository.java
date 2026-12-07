package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.IdentityLinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdentityLinkJpaRepository extends JpaRepository<IdentityLinkEntity, UUID> {

	Optional<IdentityLinkEntity> findByIssuerAndSubject(String issuer, String subject);
}
