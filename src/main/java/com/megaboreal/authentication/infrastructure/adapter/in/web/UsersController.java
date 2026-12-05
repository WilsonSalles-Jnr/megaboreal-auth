package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.application.service.CompanyUserService;
import com.megaboreal.authentication.domain.exception.ForbiddenException;
import com.megaboreal.authentication.domain.model.Headquarters;
import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.model.UserProfile;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.UserRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UsersController {

	private final CompanyUserService companyUserService;
	private final Messages messages;

	public UsersController(CompanyUserService companyUserService, Messages messages) {
		this.companyUserService = companyUserService;
		this.messages = messages;
	}

	@GetMapping
	public List<UserResponse> list() {
		Principal principal = currentPrincipal();
		requireInternalUser(principal);
		return companyUserService.listByHeadquarters(principal.headquartersId()).stream()
				.map(this::toResponse)
				.toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse create(@Valid @RequestBody UserRequest request) {
		Principal principal = currentPrincipal();
		requireInternalUser(principal);
		if (principal.profile() != UserProfile.ADMIN) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}

		Headquarters headquarters = new Headquarters();
		headquarters.setId(principal.headquartersId());

		User user = new User();
		user.setHeadquarters(headquarters);
		user.setName(request.name());
		user.setEmail(request.email());
		user.setPasswordHash(request.password());

		return toResponse(companyUserService.create(user));
	}

	private Principal currentPrincipal() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !(authentication.getDetails() instanceof Principal principal)) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}
		return principal;
	}

	private void requireInternalUser(Principal principal) {
		if (!Principal.TYPE_USER.equals(principal.type())) {
			throw new ForbiddenException(messages.get("error.forbidden"));
		}
	}

	private UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(),
				user.getProfile().name(), user.isActive());
	}
}
