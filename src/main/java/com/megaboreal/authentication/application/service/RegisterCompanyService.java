package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.Company;
import com.megaboreal.authentication.domain.model.CompanySignup;
import com.megaboreal.authentication.domain.model.Headquarters;
import com.megaboreal.authentication.domain.model.Plan;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.domain.model.UserProfile;
import com.megaboreal.authentication.domain.port.in.RegisterCompanyUseCase;
import com.megaboreal.authentication.domain.port.out.CompanyRepository;
import com.megaboreal.authentication.domain.port.out.HeadquartersRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import com.megaboreal.authentication.domain.port.out.PasswordHasher;
import com.megaboreal.authentication.domain.port.out.PlanRepository;
import com.megaboreal.authentication.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterCompanyService implements RegisterCompanyUseCase {

	private final HeadquartersRepository headquartersRepository;
	private final CompanyRepository companyRepository;
	private final PlanRepository planRepository;
	private final UserRepository userRepository;
	private final PasswordHasher passwordHasher;
	private final Messages messages;

	public RegisterCompanyService(HeadquartersRepository headquartersRepository,
			CompanyRepository companyRepository, PlanRepository planRepository,
			UserRepository userRepository, PasswordHasher passwordHasher, Messages messages) {
		this.headquartersRepository = headquartersRepository;
		this.companyRepository = companyRepository;
		this.planRepository = planRepository;
		this.userRepository = userRepository;
		this.passwordHasher = passwordHasher;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Company register(CompanySignup signup) {
		Plan plan = planRepository.findByCode(signup.planCode())
				.orElseThrow(() -> new DomainException(messages.get("error.plan.not.found")));

		if (headquartersRepository.findByCnpj(signup.headquartersCnpj()).isPresent()
				|| companyRepository.findByCnpj(signup.companyCnpj()).isPresent()) {
			throw new DomainException(messages.get("error.document.already.registered"));
		}
		if (userRepository.findByEmail(signup.adminEmail()).isPresent()) {
			throw new DomainException(messages.get("error.email.already.registered"));
		}

		Headquarters headquarters = new Headquarters();
		headquarters.setName(signup.headquartersName());
		headquarters.setCnpj(signup.headquartersCnpj());
		headquarters.setPlan(plan);
		headquarters = headquartersRepository.save(headquarters);

		Company company = new Company();
		company.setHeadquarters(headquarters);
		company.setName(signup.companyName());
		company.setCnpj(signup.companyCnpj());
		company = companyRepository.save(company);

		User admin = new User();
		admin.setHeadquarters(headquarters);
		admin.setCompany(company);
		admin.setName(signup.adminName());
		admin.setEmail(signup.adminEmail());
		admin.setPasswordHash(passwordHasher.hash(signup.adminPassword()));
		admin.setProfile(UserProfile.ADMIN);
		admin.setActive(true);
		userRepository.save(admin);

		return company;
	}
}
