package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.domain.model.InvitationStatus;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.InvitationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationJpaRepository extends JpaRepository<InvitationEntity, UUID> {

	Optional<InvitationEntity> findByTokenHash(String tokenHash);

	@Query("select count(distinct i) from InvitationEntity i join i.matrizes m "
			+ "where m.id = :matrizId and i.status = :status and i.expiresAt > :expiresAt")
	long countPendingByMatrizIdAndExpiresAtAfter(@Param("matrizId") UUID matrizId,
			@Param("status") InvitationStatus status, @Param("expiresAt") Instant expiresAt);

	@Query("select distinct i from InvitationEntity i join i.matrizes m "
			+ "where m.id in :matrizIds order by i.createdAt desc")
	List<InvitationEntity> findByMatrizIds(@Param("matrizIds") Collection<UUID> matrizIds);
}
