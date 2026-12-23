package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.model.RegisterOrganizationCommand;
import com.megaboreal.authentication.domain.port.in.ListMatrizOrganizationsUseCase;
import com.megaboreal.authentication.domain.port.in.RegisterOrganizationUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.OrganizationResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.RegisterOrganizationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/matrizes/{matrizId}/organizations")
public class MatrizOrganizationsController {

	private final ListMatrizOrganizationsUseCase listMatrizOrganizationsUseCase;
	private final RegisterOrganizationUseCase registerOrganizationUseCase;

	public MatrizOrganizationsController(ListMatrizOrganizationsUseCase listMatrizOrganizationsUseCase,
			RegisterOrganizationUseCase registerOrganizationUseCase) {
		this.listMatrizOrganizationsUseCase = listMatrizOrganizationsUseCase;
		this.registerOrganizationUseCase = registerOrganizationUseCase;
	}

	@GetMapping
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'organizations:read', #matrizId)")
	public List<OrganizationResponse> list(@PathVariable UUID matrizId) {
		return listMatrizOrganizationsUseCase.list(matrizId).stream()
				.map(OrganizationResponse::of)
				.toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'organizations:create', #matrizId)")
	public OrganizationResponse register(@PathVariable UUID matrizId,
			@Valid @RequestBody RegisterOrganizationRequest request) {
		var organization = registerOrganizationUseCase.register(new RegisterOrganizationCommand(
				matrizId, request.legalName(), request.displayName(), request.taxId()));
		return OrganizationResponse.of(organization);
	}
}
