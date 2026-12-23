package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Organization;

import java.util.List;

public interface ListMyOrganizationsUseCase {

	List<Organization> list();
}
