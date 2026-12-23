package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.port.in.ListMatrizOrganizationsUseCase;
import com.megaboreal.authentication.domain.port.out.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListMatrizOrganizationsService implements ListMatrizOrganizationsUseCase {

	private final OrganizationRepository organizationRepository;

	public ListMatrizOrganizationsService(OrganizationRepository organizationRepository) {
		this.organizationRepository = organizationRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Organization> list(UUID matrizId) {
		return organizationRepository.findByMatrizId(matrizId);
	}
}
