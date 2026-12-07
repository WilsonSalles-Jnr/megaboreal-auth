package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.IdentityProfile;

public interface GetIdentityProfileUseCase {

	IdentityProfile me();
}
