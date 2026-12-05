package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.User;

import java.util.List;

public interface ManageCompanyUsersUseCase {

	List<User> listByHeadquarters(Long headquartersId);

	User create(User user);
}
