package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.domain.port.out.MembershipRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.MembershipJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MembershipRepositoryAdapter implements MembershipRepository {

	private final MembershipJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public MembershipRepositoryAdapter(MembershipJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Membership> findById(UUID id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Membership> findByUserIdAndOrganizationId(UUID userId, UUID organizationId) {
		return jpaRepository.findByUserIdAndOrganizationId(userId, organizationId).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Membership> findByUserIdAndOrganizationIdAndStatus(UUID userId, UUID organizationId,
			MembershipStatus status) {
		return jpaRepository.findByUserIdAndOrganizationIdAndStatus(userId, organizationId, status)
				.map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> findByUserIdAndStatus(UUID userId, MembershipStatus status) {
		return jpaRepository.findByUserIdAndStatus(userId, status).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> findByOrganizationId(UUID organizationId) {
		return jpaRepository.findByOrganizationId(organizationId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public long countByOrganizationIdAndStatus(UUID organizationId, MembershipStatus status) {
		return jpaRepository.countByOrganizationIdAndStatus(organizationId, status);
	}

	@Override
	@Transactional(readOnly = true)
	public long countActiveOwners(UUID organizationId) {
		return jpaRepository.countActiveOwners(organizationId);
	}

	@Override
	@Transactional
	public Membership save(Membership membership) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(membership)));
	}
}
