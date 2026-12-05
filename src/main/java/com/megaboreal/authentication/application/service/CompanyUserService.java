package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.Headquarters;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.model.UserProfile;
import com.megaboreal.authentication.domain.port.in.ManageCompanyUsersUseCase;
import com.megaboreal.authentication.domain.port.out.HeadquartersRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PasswordHasher;
import com.megaboreal.authentication.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyUserService implements ManageCompanyUsersUseCase {

	private final UserRepository userRepository;
	private final HeadquartersRepository headquartersRepository;
	private final PasswordHasher passwordHasher;
	private final Messages messages;

	public CompanyUserService(UserRepository userRepository, HeadquartersRepository headquartersRepository,
			PasswordHasher passwordHasher, Messages messages) {
		this.userRepository = userRepository;
		this.headquartersRepository = headquartersRepository;
		this.passwordHasher = passwordHasher;
		this.messages = messages;
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> listByHeadquarters(Long headquartersId) {
		return userRepository.findByHeadquartersId(headquartersId);
	}

	@Override
	@Transactional
	public User create(User user) {
		if (user.getHeadquarters() == null || user.getHeadquarters().getId() == null) {
			throw new DomainException(messages.get("error.headquarters.not.found"));
		}
		Headquarters headquarters = headquartersRepository.findById(user.getHeadquarters().getId())
				.orElseThrow(() -> new DomainException(messages.get("error.headquarters.not.found")));

		long currentUsers = userRepository.countByHeadquartersId(headquarters.getId());
		if (currentUsers >= headquarters.getPlan().getMaxUsers()) {
			throw new DomainException(messages.get("error.plan.user.limit"));
		}
		if (userRepository.findByEmail(user.getEmail()).isPresent()) {
			throw new DomainException(messages.get("error.email.already.registered"));
		}

		user.setId(null);
		user.setHeadquarters(headquarters);
		user.setPasswordHash(passwordHasher.hash(user.getPasswordHash()));
		user.setProfile(UserProfile.USER);
		user.setActive(true);
		return userRepository.save(user);
	}
}
