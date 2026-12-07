package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.model.RegisterOrganizationCommand;

public interface RegisterOrganizationUseCase {

	Organization register(RegisterOrganizationCommand command);
}
