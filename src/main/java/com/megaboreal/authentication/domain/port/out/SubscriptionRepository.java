package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Subscription;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository {

	Optional<Subscription> findByOrganizationId(UUID organizationId);

	Optional<Subscription> findByOrganizationIdForUpdate(UUID organizationId);

	Subscription save(Subscription subscription);
}
