package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.IdentityLink;
import com.megaboreal.authentication.domain.port.out.IdentityLinkRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.IdentityLinkJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class IdentityLinkRepositoryAdapter implements IdentityLinkRepository {

	private final IdentityLinkJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public IdentityLinkRepositoryAdapter(IdentityLinkJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<IdentityLink> findByIssuerAndSubject(String issuer, String subject) {
		return jpaRepository.findByIssuerAndSubject(issuer, subject).map(mapper::toDomain);
	}

	@Override
	@Transactional
	public IdentityLink save(IdentityLink identityLink) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(identityLink)));
	}
}
