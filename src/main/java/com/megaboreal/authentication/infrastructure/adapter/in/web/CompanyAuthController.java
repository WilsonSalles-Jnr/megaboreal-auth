package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.application.service.AuthenticateUserService;
import com.megaboreal.authentication.application.service.RegisterCompanyService;
import com.megaboreal.authentication.domain.model.AuthSession;
import com.megaboreal.authentication.domain.model.Company;
import com.megaboreal.authentication.domain.model.CompanySignup;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.AuthResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.CompanySignupRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.LoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class CompanyAuthController {

	private final RegisterCompanyService registerCompanyService;
	private final AuthenticateUserService authenticateUserService;

	public CompanyAuthController(RegisterCompanyService registerCompanyService,
			AuthenticateUserService authenticateUserService) {
		this.registerCompanyService = registerCompanyService;
		this.authenticateUserService = authenticateUserService;
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public Company signup(@Valid @RequestBody CompanySignupRequest request) {
		CompanySignup signup = new CompanySignup(
				request.headquartersName(), request.headquartersCnpj(), request.planCode(),
				request.companyName(), request.companyCnpj(),
				request.adminName(), request.adminEmail(), request.adminPassword());
		return registerCompanyService.register(signup);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		AuthSession session = authenticateUserService.authenticate(request.email(), request.password());
		return new AuthResponse(session.token(), session.type(), session.name(), session.email(),
				session.companyId(), session.headquartersId());
	}
}
