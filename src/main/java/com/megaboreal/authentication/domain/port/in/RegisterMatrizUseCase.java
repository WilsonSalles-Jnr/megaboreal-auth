package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.RegisterMatrizCommand;

public interface RegisterMatrizUseCase {

	Matriz register(RegisterMatrizCommand command);
}
