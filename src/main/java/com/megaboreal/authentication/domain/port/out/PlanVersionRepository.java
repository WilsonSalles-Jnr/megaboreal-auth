package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.PlanVersion;
import com.megaboreal.authentication.domain.model.PlanVersionStatus;

import java.util.Optional;

public interface PlanVersionRepository {

	Optional<PlanVersion> findByPlanCodeAndStatus(String planCode, PlanVersionStatus status);
}
