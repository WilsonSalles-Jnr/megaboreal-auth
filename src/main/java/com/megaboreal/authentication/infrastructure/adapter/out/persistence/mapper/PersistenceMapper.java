package com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper;

import com.megaboreal.authentication.domain.model.Client;
import com.megaboreal.authentication.domain.model.Company;
import com.megaboreal.authentication.domain.model.Headquarters;
import com.megaboreal.authentication.domain.model.Plan;
import com.megaboreal.authentication.domain.model.Product;
import com.megaboreal.authentication.domain.model.Service;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.ClientEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.CompanyEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.HeadquartersEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.PlanEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.ServiceEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class PersistenceMapper {

	public Company toDomain(CompanyEntity entity) {
		if (entity == null) {
			return null;
		}
		Company domain = new Company();
		domain.setId(entity.getId());
		domain.setHeadquarters(toDomain(entity.getHeadquarters()));
		domain.setName(entity.getName());
		domain.setCnpj(entity.getCnpj());
		domain.setActive(entity.isActive());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public CompanyEntity toEntity(Company domain) {
		if (domain == null) {
			return null;
		}
		CompanyEntity entity = new CompanyEntity();
		entity.setId(domain.getId());
		entity.setHeadquarters(toReference(domain.getHeadquarters()));
		entity.setName(domain.getName());
		entity.setCnpj(domain.getCnpj());
		entity.setActive(domain.isActive());
		return entity;
	}

	public CompanyEntity toReference(Company domain) {
		if (domain == null) {
			return null;
		}
		CompanyEntity entity = new CompanyEntity();
		entity.setId(domain.getId());
		return entity;
	}

	public Headquarters toDomain(HeadquartersEntity entity) {
		if (entity == null) {
			return null;
		}
		Headquarters domain = new Headquarters();
		domain.setId(entity.getId());
		domain.setName(entity.getName());
		domain.setCnpj(entity.getCnpj());
		domain.setPlan(toDomain(entity.getPlan()));
		domain.setActive(entity.isActive());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public HeadquartersEntity toEntity(Headquarters domain) {
		if (domain == null) {
			return null;
		}
		HeadquartersEntity entity = new HeadquartersEntity();
		entity.setId(domain.getId());
		entity.setName(domain.getName());
		entity.setCnpj(domain.getCnpj());
		entity.setPlan(toReference(domain.getPlan()));
		entity.setActive(domain.isActive());
		return entity;
	}

	public HeadquartersEntity toReference(Headquarters domain) {
		if (domain == null) {
			return null;
		}
		HeadquartersEntity entity = new HeadquartersEntity();
		entity.setId(domain.getId());
		return entity;
	}

	public Plan toDomain(PlanEntity entity) {
		if (entity == null) {
			return null;
		}
		Plan domain = new Plan();
		domain.setId(entity.getId());
		domain.setCode(entity.getCode());
		domain.setName(entity.getName());
		domain.setMaxUsers(entity.getMaxUsers());
		domain.setMonthlyPrice(entity.getMonthlyPrice());
		domain.setActive(entity.isActive());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public PlanEntity toEntity(Plan domain) {
		if (domain == null) {
			return null;
		}
		PlanEntity entity = new PlanEntity();
		entity.setId(domain.getId());
		entity.setCode(domain.getCode());
		entity.setName(domain.getName());
		entity.setMaxUsers(domain.getMaxUsers());
		entity.setMonthlyPrice(domain.getMonthlyPrice());
		entity.setActive(domain.isActive());
		return entity;
	}

	public PlanEntity toReference(Plan domain) {
		if (domain == null) {
			return null;
		}
		PlanEntity entity = new PlanEntity();
		entity.setId(domain.getId());
		return entity;
	}

	public User toDomain(UserEntity entity) {
		if (entity == null) {
			return null;
		}
		User domain = new User();
		domain.setId(entity.getId());
		domain.setHeadquarters(toDomain(entity.getHeadquarters()));
		domain.setCompany(toDomain(entity.getCompany()));
		domain.setName(entity.getName());
		domain.setEmail(entity.getEmail());
		domain.setPasswordHash(entity.getPasswordHash());
		domain.setProfile(entity.getProfile());
		domain.setActive(entity.isActive());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public UserEntity toEntity(User domain) {
		if (domain == null) {
			return null;
		}
		UserEntity entity = new UserEntity();
		entity.setId(domain.getId());
		entity.setHeadquarters(toReference(domain.getHeadquarters()));
		entity.setCompany(toReference(domain.getCompany()));
		entity.setName(domain.getName());
		entity.setEmail(domain.getEmail());
		entity.setPasswordHash(domain.getPasswordHash());
		entity.setProfile(domain.getProfile());
		entity.setActive(domain.isActive());
		return entity;
	}

	public Client toDomain(ClientEntity entity) {
		if (entity == null) {
			return null;
		}
		Client domain = new Client();
		domain.setId(entity.getId());
		domain.setName(entity.getName());
		domain.setEmail(entity.getEmail());
		domain.setCpf(entity.getCpf());
		domain.setPasswordHash(entity.getPasswordHash());
		domain.setPhone(entity.getPhone());
		domain.setActive(entity.isActive());
		domain.setEmailVerified(entity.isEmailVerified());
		domain.setVerificationToken(entity.getVerificationToken());
		domain.setVerificationTokenExpiresAt(entity.getVerificationTokenExpiresAt());
		domain.setPasswordResetToken(entity.getPasswordResetToken());
		domain.setPasswordResetTokenExpiresAt(entity.getPasswordResetTokenExpiresAt());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public ClientEntity toEntity(Client domain) {
		if (domain == null) {
			return null;
		}
		ClientEntity entity = new ClientEntity();
		entity.setId(domain.getId());
		entity.setName(domain.getName());
		entity.setEmail(domain.getEmail());
		entity.setCpf(domain.getCpf());
		entity.setPasswordHash(domain.getPasswordHash());
		entity.setPhone(domain.getPhone());
		entity.setActive(domain.isActive());
		entity.setEmailVerified(domain.isEmailVerified());
		entity.setVerificationToken(domain.getVerificationToken());
		entity.setVerificationTokenExpiresAt(domain.getVerificationTokenExpiresAt());
		entity.setPasswordResetToken(domain.getPasswordResetToken());
		entity.setPasswordResetTokenExpiresAt(domain.getPasswordResetTokenExpiresAt());
		return entity;
	}

	public Product toDomain(ProductEntity entity) {
		if (entity == null) {
			return null;
		}
		Product domain = new Product();
		domain.setId(entity.getId());
		domain.setCompany(toDomain(entity.getCompany()));
		domain.setName(entity.getName());
		domain.setDescription(entity.getDescription());
		domain.setPrice(entity.getPrice());
		domain.setActive(entity.isActive());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public ProductEntity toEntity(Product domain) {
		if (domain == null) {
			return null;
		}
		ProductEntity entity = new ProductEntity();
		entity.setId(domain.getId());
		entity.setCompany(toReference(domain.getCompany()));
		entity.setName(domain.getName());
		entity.setDescription(domain.getDescription());
		entity.setPrice(domain.getPrice());
		entity.setActive(domain.isActive());
		return entity;
	}

	public Service toDomain(ServiceEntity entity) {
		if (entity == null) {
			return null;
		}
		Service domain = new Service();
		domain.setId(entity.getId());
		domain.setCompany(toDomain(entity.getCompany()));
		domain.setName(entity.getName());
		domain.setDescription(entity.getDescription());
		domain.setPrice(entity.getPrice());
		domain.setDurationMinutes(entity.getDurationMinutes());
		domain.setActive(entity.isActive());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public ServiceEntity toEntity(Service domain) {
		if (domain == null) {
			return null;
		}
		ServiceEntity entity = new ServiceEntity();
		entity.setId(domain.getId());
		entity.setCompany(toReference(domain.getCompany()));
		entity.setName(domain.getName());
		entity.setDescription(domain.getDescription());
		entity.setPrice(domain.getPrice());
		entity.setDurationMinutes(domain.getDurationMinutes());
		entity.setActive(domain.isActive());
		return entity;
	}
}
