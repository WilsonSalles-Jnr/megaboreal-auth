package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.model.IdentityProfile;
import com.megaboreal.authentication.domain.model.Membership;
import com.megaboreal.authentication.domain.port.in.GetIdentityProfileUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.MeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class IdentityController {

	private final GetIdentityProfileUseCase getIdentityProfileUseCase;

	public IdentityController(GetIdentityProfileUseCase getIdentityProfileUseCase) {
		this.getIdentityProfileUseCase = getIdentityProfileUseCase;
	}

	@GetMapping("/me")
	public MeResponse me() {
		IdentityProfile profile = getIdentityProfileUseCase.me();
		List<MeResponse.MembershipSummary> memberships = profile.memberships().stream()
				.map(membership -> toSummary(profile, membership))
				.toList();
		return new MeResponse(profile.user().getId(), profile.user().getDisplayName(),
				profile.user().getEmail(), profile.user().getStatus().name(), memberships);
	}

	private MeResponse.MembershipSummary toSummary(IdentityProfile profile, Membership membership) {
		Set<String> permissions = profile.permissionsByMembershipId()
				.getOrDefault(membership.getId(), Set.of());
		return new MeResponse.MembershipSummary(
				membership.getId(),
				membership.getOrganization().getId(),
				membership.getOrganization().getDisplayName(),
				membership.getStatus().name(),
				membership.getRoles().stream().map(r -> r.getCode()).sorted().toList(),
				permissions.stream().sorted().toList());
	}
}
