package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Headquarters;

import java.util.Optional;

public interface HeadquartersRepository {

	Optional<Headquarters> findById(Long id);

	Optional<Headquarters> findByCnpj(String cnpj);

	Headquarters save(Headquarters headquarters);
}
