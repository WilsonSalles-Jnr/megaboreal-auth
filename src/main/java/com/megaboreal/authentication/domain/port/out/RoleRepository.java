package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Role;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository {

	Optional<Role> findById(UUID id);

	Optional<Role> findByCode(String code);
}
