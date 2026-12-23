package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.domain.model.MembershipStatus;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.MembershipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipJpaRepository extends JpaRepository<MembershipEntity, UUID> {

	Optional<MembershipEntity> findByUserIdAndMatriz_Id(UUID userId, UUID matrizId);

	Optional<MembershipEntity> findByUserIdAndMatriz_IdAndStatus(UUID userId, UUID matrizId,
			MembershipStatus status);

	List<MembershipEntity> findByUserIdAndStatus(UUID userId, MembershipStatus status);

	List<MembershipEntity> findByMatriz_Id(UUID matrizId);

	long countByMatriz_IdAndStatus(UUID matrizId, MembershipStatus status);

	@Query("select count(m) from MembershipEntity m join m.roles r "
			+ "where m.matriz.id = :matrizId and m.status = 'ACTIVE' and r.code = 'OWNER'")
	long countActiveOwners(@Param("matrizId") UUID matrizId);
}
