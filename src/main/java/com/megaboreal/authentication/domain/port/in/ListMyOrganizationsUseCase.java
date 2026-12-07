package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Membership;

import java.util.List;

public interface ListMyOrganizationsUseCase {

	List<Membership> list();
}
