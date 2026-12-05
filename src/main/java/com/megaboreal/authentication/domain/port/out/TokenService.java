package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.Principal;

public interface TokenService {

	String emitir(Principal principal);

	Principal validar(String token);
}
