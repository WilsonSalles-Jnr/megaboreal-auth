package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.AuthSession;

public interface AuthenticateClientUseCase {

	AuthSession authenticate(String email, String password);
}
