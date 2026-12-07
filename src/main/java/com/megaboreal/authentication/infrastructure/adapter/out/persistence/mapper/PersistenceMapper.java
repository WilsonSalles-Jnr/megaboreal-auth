package com.megaboreal.authentication.infrastructure.adapter.out.persistence.mapper;

import com.megaboreal.authentication.domain.model.AuditEvent;
import com.megaboreal.authentication.domain.model.Branch;
import com.megaboreal.authentication.domain.model.IdentityLink;
import com.megaboreal.authentication.domain.model.Invitation;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.model.Organization;
import com.megaboreal.authentication.domain.model.PlanEntitlement;
import com.megaboreal.authentication.domain.model.PlanVersion;
import com.megaboreal.authentication.domain.model.Role;
import com.megaboreal.authentication.domain.model.Subscription;
import com.megaboreal.authentication.domain.model.User;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.AuditEventEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.BranchEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.IdentityLinkEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.InvitationEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.MembershipEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.OrganizationEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.PlanEntitlementEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.PlanVersionEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.RoleEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.SubscriptionEntity;
import com.megaboreal.authentication.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class PersistenceMapper {

	public User toDomain(UserEntity entity) {
		if (entity == null) {
			return null;
		}
		User domain = new User();
		domain.setId(entity.getId());
		domain.setStatus(entity.getStatus());
		domain.setDisplayName(entity.getDisplayName());
		domain.setEmail(entity.getEmail());
		domain.setPhone(entity.getPhone());
		domain.setEmailVerifiedAt(entity.getEmailVerifiedAt());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		domain.setDeletedAt(entity.getDeletedAt());
		return domain;
	}

	public UserEntity toEntity(User domain) {
		if (domain == null) {
			return null;
		}
		UserEntity entity = new UserEntity();
		entity.setId(domain.getId());
		entity.setStatus(domain.getStatus());
		entity.setDisplayName(domain.getDisplayName());
		entity.setEmail(domain.getEmail());
		entity.setPhone(domain.getPhone());
		entity.setEmailVerifiedAt(domain.getEmailVerifiedAt());
		entity.setDeletedAt(domain.getDeletedAt());
		return entity;
	}

	public UserEntity toUserReference(User domain) {
		return domain != null ? toUserReference(domain.getId()) : null;
	}

	public UserEntity toUserReference(UUID userId) {
		UserEntity entity = new UserEntity();
		entity.setId(userId);
		return entity;
	}

	public IdentityLink toDomain(IdentityLinkEntity entity) {
		if (entity == null) {
			return null;
		}
		IdentityLink domain = new IdentityLink();
		domain.setId(entity.getId());
		domain.setUserId(entity.getUser() != null ? entity.getUser().getId() : null);
		domain.setIssuer(entity.getIssuer());
		domain.setSubject(entity.getSubject());
		domain.setCreatedAt(entity.getCreatedAt());
		return domain;
	}

	public IdentityLinkEntity toEntity(IdentityLink domain) {
		if (domain == null) {
			return null;
		}
		IdentityLinkEntity entity = new IdentityLinkEntity();
		entity.setId(domain.getId());
		entity.setUser(toUserReference(domain.getUserId()));
		entity.setIssuer(domain.getIssuer());
		entity.setSubject(domain.getSubject());
		return entity;
	}

	public Organization toDomain(OrganizationEntity entity) {
		if (entity == null) {
			return null;
		}
		Organization domain = new Organization();
		domain.setId(entity.getId());
		domain.setLegalName(entity.getLegalName());
		domain.setDisplayName(entity.getDisplayName());
		domain.setTaxId(entity.getTaxId());
		domain.setStatus(entity.getStatus());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public OrganizationEntity toEntity(Organization domain) {
		if (domain == null) {
			return null;
		}
		OrganizationEntity entity = new OrganizationEntity();
		entity.setId(domain.getId());
		entity.setLegalName(domain.getLegalName());
		entity.setDisplayName(domain.getDisplayName());
		entity.setTaxId(domain.getTaxId());
		entity.setStatus(domain.getStatus());
		return entity;
	}

	public OrganizationEntity toOrganizationReference(Organization domain) {
		return domain != null ? toOrganizationReference(domain.getId()) : null;
	}

	public OrganizationEntity toOrganizationReference(UUID organizationId) {
		OrganizationEntity entity = new OrganizationEntity();
		entity.setId(organizationId);
		return entity;
	}

	public Branch toDomain(BranchEntity entity) {
		if (entity == null) {
			return null;
		}
		Branch domain = new Branch();
		domain.setId(entity.getId());
		domain.setOrganizationId(entity.getOrganization() != null ? entity.getOrganization().getId() : null);
		domain.setTenantId(entity.getTenantId());
		domain.setName(entity.getName());
		domain.setStatus(entity.getStatus());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public Role toDomain(RoleEntity entity) {
		if (entity == null) {
			return null;
		}
		Role domain = new Role();
		domain.setId(entity.getId());
		domain.setCode(entity.getCode());
		domain.setName(entity.getName());
		domain.setDescription(entity.getDescription());
		domain.setCreatedAt(entity.getCreatedAt());
		return domain;
	}

	public RoleEntity toRoleReference(Role domain) {
		return domain != null ? toRoleReference(domain.getId()) : null;
	}

	public RoleEntity toRoleReference(UUID roleId) {
		RoleEntity entity = new RoleEntity();
		entity.setId(roleId);
		return entity;
	}

	public Membership toDomain(MembershipEntity entity) {
		if (entity == null) {
			return null;
		}
		Membership domain = new Membership();
		domain.setId(entity.getId());
		domain.setUser(toDomain(entity.getUser()));
		domain.setOrganization(toDomain(entity.getOrganization()));
		domain.setStatus(entity.getStatus());
		domain.setMembershipType(entity.getMembershipType());
		domain.setInvitedBy(entity.getInvitedBy());
		domain.setRoles(entity.getRoles().stream().map(this::toDomain).collect(Collectors.toSet()));
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		domain.setRevokedAt(entity.getRevokedAt());
		return domain;
	}

	public MembershipEntity toEntity(Membership domain) {
		if (domain == null) {
			return null;
		}
		MembershipEntity entity = new MembershipEntity();
		entity.setId(domain.getId());
		entity.setUser(toUserReference(domain.getUser()));
		entity.setOrganization(toOrganizationReference(domain.getOrganization()));
		entity.setStatus(domain.getStatus());
		entity.setMembershipType(domain.getMembershipType());
		entity.setInvitedBy(domain.getInvitedBy());
		entity.setRoles(domain.getRoles().stream()
				.map(role -> role.getId() != null ? toRoleReference(role.getId()) : toRoleReference(role))
				.collect(Collectors.toSet()));
		entity.setRevokedAt(domain.getRevokedAt());
		return entity;
	}

	public PlanVersion toDomain(PlanVersionEntity entity) {
		if (entity == null) {
			return null;
		}
		PlanVersion domain = new PlanVersion();
		domain.setId(entity.getId());
		domain.setPlanId(entity.getPlan() != null ? entity.getPlan().getId() : null);
		domain.setPlanCode(entity.getPlan() != null ? entity.getPlan().getCode() : null);
		domain.setVersion(entity.getVersion());
		domain.setStatus(entity.getStatus());
		domain.setMonthlyPrice(entity.getMonthlyPrice());
		domain.setEffectiveFrom(entity.getEffectiveFrom());
		domain.setCreatedAt(entity.getCreatedAt());
		return domain;
	}

	public Subscription toDomain(SubscriptionEntity entity) {
		if (entity == null) {
			return null;
		}
		Subscription domain = new Subscription();
		domain.setId(entity.getId());
		domain.setOrganizationId(entity.getOrganization() != null ? entity.getOrganization().getId() : null);
		domain.setPlanVersionId(entity.getPlanVersion() != null ? entity.getPlanVersion().getId() : null);
		domain.setStatus(entity.getStatus());
		domain.setCurrentPeriodStart(entity.getCurrentPeriodStart());
		domain.setCurrentPeriodEnd(entity.getCurrentPeriodEnd());
		domain.setGracePeriodUntil(entity.getGracePeriodUntil());
		domain.setBillingCustomerRef(entity.getBillingCustomerRef());
		domain.setBillingSubscriptionRef(entity.getBillingSubscriptionRef());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setUpdatedAt(entity.getUpdatedAt());
		return domain;
	}

	public SubscriptionEntity toEntity(Subscription domain) {
		if (domain == null) {
			return null;
		}
		SubscriptionEntity entity = new SubscriptionEntity();
		entity.setId(domain.getId());
		entity.setOrganization(toOrganizationReference(domain.getOrganizationId()));
		entity.setPlanVersion(toPlanVersionReference(domain.getPlanVersionId()));
		entity.setStatus(domain.getStatus());
		entity.setCurrentPeriodStart(domain.getCurrentPeriodStart());
		entity.setCurrentPeriodEnd(domain.getCurrentPeriodEnd());
		entity.setGracePeriodUntil(domain.getGracePeriodUntil());
		entity.setBillingCustomerRef(domain.getBillingCustomerRef());
		entity.setBillingSubscriptionRef(domain.getBillingSubscriptionRef());
		return entity;
	}

	public PlanVersionEntity toPlanVersionReference(UUID planVersionId) {
		PlanVersionEntity entity = new PlanVersionEntity();
		entity.setId(planVersionId);
		return entity;
	}

	public PlanEntitlement toDomain(PlanEntitlementEntity entity) {
		if (entity == null) {
			return null;
		}
		PlanEntitlement domain = new PlanEntitlement();
		domain.setId(entity.getId());
		domain.setPlanVersionId(entity.getPlanVersion() != null ? entity.getPlanVersion().getId() : null);
		domain.setEntitlementKey(entity.getEntitlementKey());
		domain.setValueType(entity.getValueType());
		domain.setValue(entity.getValue());
		domain.setEffectiveFrom(entity.getEffectiveFrom());
		domain.setCreatedAt(entity.getCreatedAt());
		return domain;
	}

	public Invitation toDomain(InvitationEntity entity) {
		if (entity == null) {
			return null;
		}
		Invitation domain = new Invitation();
		domain.setId(entity.getId());
		domain.setOrganizationId(entity.getOrganization() != null ? entity.getOrganization().getId() : null);
		domain.setEmail(entity.getEmail());
		domain.setRoleId(entity.getRole() != null ? entity.getRole().getId() : null);
		domain.setTokenHash(entity.getTokenHash());
		domain.setStatus(entity.getStatus());
		domain.setExpiresAt(entity.getExpiresAt());
		domain.setInvitedBy(entity.getInvitedBy());
		domain.setCreatedAt(entity.getCreatedAt());
		domain.setAcceptedAt(entity.getAcceptedAt());
		domain.setRevokedAt(entity.getRevokedAt());
		return domain;
	}

	public InvitationEntity toEntity(Invitation domain) {
		if (domain == null) {
			return null;
		}
		InvitationEntity entity = new InvitationEntity();
		entity.setId(domain.getId());
		entity.setOrganization(toOrganizationReference(domain.getOrganizationId()));
		entity.setEmail(domain.getEmail());
		entity.setRole(domain.getRoleId() != null ? toRoleReference(domain.getRoleId()) : null);
		entity.setTokenHash(domain.getTokenHash());
		entity.setStatus(domain.getStatus());
		entity.setExpiresAt(domain.getExpiresAt());
		entity.setInvitedBy(domain.getInvitedBy());
		entity.setAcceptedAt(domain.getAcceptedAt());
		entity.setRevokedAt(domain.getRevokedAt());
		return entity;
	}

	public AuditEvent toDomain(AuditEventEntity entity) {
		if (entity == null) {
			return null;
		}
		AuditEvent domain = new AuditEvent();
		domain.setId(entity.getId());
		domain.setEventType(entity.getEventType());
		domain.setActorUserId(entity.getActorUserId());
		domain.setOrganizationId(entity.getOrganizationId());
		domain.setTenantId(entity.getTenantId());
		domain.setResult(entity.getResult());
		domain.setIp(entity.getIp());
		domain.setUserAgent(entity.getUserAgent());
		domain.setTraceId(entity.getTraceId());
		domain.setDetails(entity.getDetails());
		domain.setCreatedAt(entity.getCreatedAt());
		return domain;
	}

	public AuditEventEntity toEntity(AuditEvent domain) {
		if (domain == null) {
			return null;
		}
		AuditEventEntity entity = new AuditEventEntity();
		entity.setId(domain.getId());
		entity.setEventType(domain.getEventType());
		entity.setActorUserId(domain.getActorUserId());
		entity.setOrganizationId(domain.getOrganizationId());
		entity.setTenantId(domain.getTenantId());
		entity.setResult(domain.getResult());
		entity.setIp(domain.getIp());
		entity.setUserAgent(domain.getUserAgent());
		entity.setTraceId(domain.getTraceId());
		entity.setDetails(domain.getDetails());
		return entity;
	}
}
