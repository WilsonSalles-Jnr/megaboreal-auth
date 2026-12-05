package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.JsonWebKey;

import java.util.List;

public interface GetJwksUseCase {

	List<JsonWebKey> publicKeys();
}
