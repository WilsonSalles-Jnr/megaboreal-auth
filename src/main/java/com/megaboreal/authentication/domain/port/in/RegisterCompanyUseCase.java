package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Company;
import com.megaboreal.authentication.domain.model.CompanySignup;

public interface RegisterCompanyUseCase {

	Company register(CompanySignup signup);
}
