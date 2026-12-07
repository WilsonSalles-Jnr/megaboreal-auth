package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.RegisterOrganizationCommand;
import com.megaboreal.authentication.domain.port.in.ListMyOrganizationsUseCase;
import com.megaboreal.authentication.domain.port.in.RegisterOrganizationUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.OrganizationResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.RegisterOrganizationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationsController {

	private final ListMyOrganizationsUseCase listMyOrganizationsUseCase;
	private final RegisterOrganizationUseCase registerOrganizationUseCase;

	public OrganizationsController(ListMyOrganizationsUseCase listMyOrganizationsUseCase,
			RegisterOrganizationUseCase registerOrganizationUseCase) {
		this.listMyOrganizationsUseCase = listMyOrganizationsUseCase;
		this.registerOrganizationUseCase = registerOrganizationUseCase;
	}

	@GetMapping
	public List<OrganizationResponse.MembershipView> list() {
		return listMyOrganizationsUseCase.list().stream()
				.map(OrganizationResponse.MembershipView::of)
				.toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrganizationResponse register(@Valid @RequestBody RegisterOrganizationRequest request) {
		var organization = registerOrganizationUseCase.register(new RegisterOrganizationCommand(
				request.legalName(), request.displayName(), request.taxId(), request.planCode()));
		return OrganizationResponse.of(organization);
	}
}
