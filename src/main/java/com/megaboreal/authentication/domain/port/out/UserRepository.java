package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

	Optional<User> findById(Long id);

	Optional<User> findByEmail(String email);

	List<User> findByCompanyId(Long companyId);

	List<User> findByHeadquartersId(Long headquartersId);

	long countByHeadquartersId(Long headquartersId);

	User save(User user);

	void deleteById(Long id);
}
