package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Client;

public interface RegisterClientUseCase {

	Client register(Client client);
}
