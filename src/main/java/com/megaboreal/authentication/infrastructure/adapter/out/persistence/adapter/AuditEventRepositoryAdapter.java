package com.megaboreal.authentication.infrastructure.adapter.out.persistence.adapter;

import com.megaboreal.authentication.domain.model.AuditEvent;
import com.megaboreal.authentication.domain.port.out.AuditEventRepository;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository.AuditEventJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AuditEventRepositoryAdapter implements AuditEventRepository {

	private final AuditEventJpaRepository jpaRepository;
	private final PersistenceMapper mapper;

	public AuditEventRepositoryAdapter(AuditEventJpaRepository jpaRepository, PersistenceMapper mapper) {
		this.jpaRepository = jpaRepository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public AuditEvent save(AuditEvent auditEvent) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(auditEvent)));
	}
}
