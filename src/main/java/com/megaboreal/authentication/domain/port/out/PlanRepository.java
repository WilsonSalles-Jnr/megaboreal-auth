package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Plan;

import java.util.List;
import java.util.Optional;

public interface PlanRepository {

	Optional<Plan> findById(Long id);

	Optional<Plan> findByCode(String code);

	List<Plan> findAll();
}
