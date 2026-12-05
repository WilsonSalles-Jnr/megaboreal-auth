package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Company;

import java.util.Optional;

public interface CompanyRepository {

	Optional<Company> findById(Long id);

	Optional<Company> findByCnpj(String cnpj);

	Company save(Company company);
}
