package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.port.out.UserRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepository {

	private final UserJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public UserRepositoryAdapter(UserJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<User> findById(Long id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<User> findByEmail(String email) {
		return jpaRepository.findByEmail(email).map(mapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> findByCompanyId(Long companyId) {
		return jpaRepository.findByCompanyId(companyId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> findByHeadquartersId(Long headquartersId) {
		return jpaRepository.findByHeadquartersId(headquartersId).stream().map(mapper::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public long countByHeadquartersId(Long headquartersId) {
		return jpaRepository.countByHeadquartersId(headquartersId);
	}

	@Override
	@Transactional
	public User save(User user) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(user)));
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		jpaRepository.deleteById(id);
	}
}
