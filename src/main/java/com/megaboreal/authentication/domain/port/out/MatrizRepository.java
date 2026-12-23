package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Matriz;

import java.util.Optional;
import java.util.UUID;

public interface MatrizRepository {

	Optional<Matriz> findById(UUID id);

	boolean existsByName(String name);

	Matriz save(Matriz matriz);
}
