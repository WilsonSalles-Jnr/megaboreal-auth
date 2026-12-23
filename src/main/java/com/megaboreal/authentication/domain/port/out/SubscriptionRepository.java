package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Subscription;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository {

	Optional<Subscription> findByMatrizId(UUID matrizId);

	Optional<Subscription> findByMatrizIdForUpdate(UUID matrizId);

	Subscription save(Subscription subscription);
}
