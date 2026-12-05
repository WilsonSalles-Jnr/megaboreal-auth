package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.AuthSession;

public interface AuthenticateUserUseCase {

	AuthSession authenticate(String email, String password);
}
