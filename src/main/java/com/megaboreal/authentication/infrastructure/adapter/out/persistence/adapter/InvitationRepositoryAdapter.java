package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.InvitationEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.InvitationJpaRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.MatrizJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class InvitationRepositoryAdapter implements InvitationRepository {

	private final InvitationJpaRepository jpaRepository;
	private final MatrizJpaRepository matrizJpaRepository;
	private final PersistenceMapper mapper;

	public InvitationRepositoryAdapter(InvitationJpaRepository jpaRepository,
			MatrizJpaRepository matrizJpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.matrizJpaRepository = matrizJpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Invitation> findById(UUID id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Invitation> findByTokenHash(String tokenHash) {
		return jpaRepository.findByTokenHash(tokenHash).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Invitation> findByMatrizIds(Collection<UUID> matrizIds) {
		return jpaRepository.findByMatrizIds(matrizIds).stream()
				.map(mapper::toDomain)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public long countByMatrizIdAndStatusAndExpiresAtAfter(UUID matrizId,
			InvitationStatus status, Instant expiresAt) {
		return jpaRepository.countPendingByMatrizIdAndExpiresAtAfter(matrizId, status, expiresAt);
	}

	@Override
	@Transactional
	public Invitation save(Invitation invitation) {
		InvitationEntity entity = mapper.toEntity(invitation);
		entity.getMatrizes().clear();
		invitation.getMatrizIds().stream()
				.map(matrizJpaRepository::getReferenceById)
				.forEach(entity.getMatrizes()::add);
		return mapper.toDomain(jpaRepository.save(entity));
	}
}
