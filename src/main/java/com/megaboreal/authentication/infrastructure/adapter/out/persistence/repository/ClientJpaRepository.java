package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientJpaRepository extends JpaRepository<ClientEntity, Long> {

	Optional<ClientEntity> findByEmail(String email);

	Optional<ClientEntity> findByCpf(String cpf);

	Optional<ClientEntity> findByVerificationToken(String verificationToken);

	Optional<ClientEntity> findByPasswordResetToken(String passwordResetToken);
}
