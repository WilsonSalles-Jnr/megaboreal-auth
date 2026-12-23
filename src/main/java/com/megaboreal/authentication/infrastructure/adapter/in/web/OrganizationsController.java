package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.port.in.ListMyOrganizationsUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.OrganizationResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationsController {

	private final ListMyOrganizationsUseCase listMyOrganizationsUseCase;

	public OrganizationsController(ListMyOrganizationsUseCase listMyOrganizationsUseCase) {
		this.listMyOrganizationsUseCase = listMyOrganizationsUseCase;
	}

	@GetMapping
	public List<OrganizationResponse> list() {
		return listMyOrganizationsUseCase.list().stream()
				.map(OrganizationResponse::of)
				.toList();
	}
}
