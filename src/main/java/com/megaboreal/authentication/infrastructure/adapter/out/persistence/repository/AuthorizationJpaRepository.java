package com.megaboreal.authentication.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Set;
import java.util.UUID;

public interface AuthorizationJpaRepository extends Repository<Object, UUID> {

	@Query("select distinct p.code from MembershipEntity m "
			+ "join m.roles r join r.permissions p where m.id = :membershipId")
	Set<String> findPermissionCodes(@Param("membershipId") UUID membershipId);
}
