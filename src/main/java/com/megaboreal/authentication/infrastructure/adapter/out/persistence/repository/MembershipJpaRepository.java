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

	Optional<MembershipEntity> findByUserIdAndOrganizationId(UUID userId, UUID organizationId);

	Optional<MembershipEntity> findByUserIdAndOrganizationIdAndStatus(UUID userId, UUID organizationId,
			MembershipStatus status);

	List<MembershipEntity> findByUserIdAndStatus(UUID userId, MembershipStatus status);

	List<MembershipEntity> findByOrganizationId(UUID organizationId);

	long countByOrganizationIdAndStatus(UUID organizationId, MembershipStatus status);

	@Query("select count(m) from MembershipEntity m join m.roles r "
			+ "where m.organization.id = :organizationId and m.status = 'ACTIVE' and r.code = 'OWNER'")
	long countActiveOwners(@Param("organizationId") UUID organizationId);
}
