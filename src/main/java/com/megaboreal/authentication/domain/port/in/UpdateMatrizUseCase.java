package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.UpdateMatrizCommand;

import java.util.UUID;

public interface UpdateMatrizUseCase {

	Matriz update(UUID matrizId, UpdateMatrizCommand command);
}
