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
	public Optional<Membership> findByUserIdAndMatrizId(UUID userId, UUID matrizId) {
		return jpaRepository.findByUserIdAndMatriz_Id(userId, matrizId).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Membership> findByUserIdAndMatrizIdAndStatus(UUID userId, UUID matrizId,
			MembershipStatus status) {
		return jpaRepository.findByUserIdAndMatriz_IdAndStatus(userId, matrizId, status)
				.map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> findByUserIdAndStatus(UUID userId, MembershipStatus status) {
		return jpaRepository.findByUserIdAndStatus(userId, status).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Membership> findByMatrizId(UUID matrizId) {
		return jpaRepository.findByMatriz_Id(matrizId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public long countByMatrizIdAndStatus(UUID matrizId, MembershipStatus status) {
		return jpaRepository.countByMatriz_IdAndStatus(matrizId, status);
	}

	@Override
	@Transactional(readOnly = true)
	public long countActiveOwners(UUID matrizId) {
		return jpaRepository.countActiveOwners(matrizId);
	}

	@Override
	@Transactional
	public Membership save(Membership membership) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(membership)));
	}
}
