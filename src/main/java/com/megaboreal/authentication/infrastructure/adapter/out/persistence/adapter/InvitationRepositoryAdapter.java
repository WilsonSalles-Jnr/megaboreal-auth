package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.domain.port.out.InvitationRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.InvitationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class InvitationRepositoryAdapter implements InvitationRepository {

	private final InvitationJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public InvitationRepositoryAdapter(InvitationJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Invitation> findByTokenHash(String tokenHash) {
		return jpaRepository.findByTokenHash(tokenHash).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Invitation> findByOrganizationIdAndStatus(UUID organizationId, InvitationStatus status) {
		return jpaRepository.findByOrganizationIdAndStatus(organizationId, status).stream()
				.map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public long countByOrganizationIdAndStatusAndExpiresAtAfter(UUID organizationId,
			InvitationStatus status, Instant expiresAt) {
		return jpaRepository.countByOrganizationIdAndStatusAndExpiresAtAfter(organizationId, status, expiresAt);
	}

	@Override
	@Transactional
	public Invitation save(Invitation invitation) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(invitation)));
	}
}
