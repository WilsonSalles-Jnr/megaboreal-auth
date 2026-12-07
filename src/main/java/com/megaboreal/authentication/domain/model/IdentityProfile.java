package com.megaboreal.authentication.domain.model;

import java.util.List;
import java.util.UUID;

public record IdentityProfile(User user, List<Membership> memberships) {
}
