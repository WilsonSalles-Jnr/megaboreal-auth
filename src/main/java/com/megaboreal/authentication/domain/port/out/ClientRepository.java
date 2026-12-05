package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepository {

	Optional<Client> findById(Long id);

	Optional<Client> findByEmail(String email);

	Optional<Client> findByCpf(String cpf);

	Optional<Client> findByVerificationToken(String verificationToken);

	Optional<Client> findByPasswordResetToken(String passwordResetToken);

	List<Client> findAll();

	Client save(Client client);

	void deleteById(Long id);
}
