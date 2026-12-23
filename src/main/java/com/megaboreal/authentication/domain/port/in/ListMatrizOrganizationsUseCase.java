package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Organization;

import java.util.List;
import java.util.UUID;

public interface ListMatrizOrganizationsUseCase {

	List<Organization> list(UUID matrizId);
}
