package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.PlanEntitlement;

import java.util.List;
import java.util.UUID;

public interface PlanEntitlementRepository {

	List<PlanEntitlement> findByPlanVersionId(UUID planVersionId);
}
