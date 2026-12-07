package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.MembershipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;
import java.util.UUID;

public interface AuthorizationJpaRepository extends JpaRepository<MembershipEntity, UUID> {

	@Query("select distinct p.code from MembershipEntity m "
			+ "join m.roles r join r.permissions p where m.id = :membershipId")
	Set<String> findPermissionCodes(@Param("membershipId") UUID membershipId);
}
