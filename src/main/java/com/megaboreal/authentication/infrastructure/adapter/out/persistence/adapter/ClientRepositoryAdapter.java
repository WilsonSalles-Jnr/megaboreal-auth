package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Client;
import com.megaboreal.authentication.domain.port.out.ClientRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ClientRepositoryAdapter implements ClientRepository {

	private final ClientJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public ClientRepositoryAdapter(ClientJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	public Optional<Client> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	public Optional<Client> findByEmail(String email) {
		return jpaRepository.findByEmail(email).map(mapper::toDomain);
	}

	@Override
	public Optional<Client> findByCpf(String cpf) {
		return jpaRepository.findByCpf(cpf).map(mapper::toDomain);
	}

	@Override
	public Optional<Client> findByVerificationToken(String verificationToken) {
		return jpaRepository.findByVerificationToken(verificationToken).map(mapper::toDomain);
	}

	@Override
	public Optional<Client> findByPasswordResetToken(String passwordResetToken) {
		return jpaRepository.findByPasswordResetToken(passwordResetToken).map(mapper::toDomain);
	}

	@Override
	public List<Client> findAll() {
		return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
	}

	@Override
	public Client save(Client client) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(client)));
	}

	@Override
	public void deleteById(Long id) {
		jpaRepository.deleteById(id);
	}
}
