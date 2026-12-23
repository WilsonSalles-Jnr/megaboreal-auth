package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.exception.DomainException;
import com.megaboreal.authentication.domain.model.EntityStatus;
import com.megaboreal.authentication.domain.model.Matriz;
import com.megaboreal.authentication.domain.model.UpdateMatrizCommand;
import com.megaboreal.authentication.domain.port.in.UpdateMatrizUseCase;
import com.megaboreal.authentication.domain.port.out.MatrizRepository;
import com.megaboreal.authentication.domain.port.out.Messages;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateMatrizService implements UpdateMatrizUseCase {

	private final IdentityContextService identityContextService;
	private final MatrizRepository matrizRepository;
	private final AuditEvents auditEvents;
	private final Messages messages;

	public UpdateMatrizService(IdentityContextService identityContextService,
			MatrizRepository matrizRepository, AuditEvents auditEvents, Messages messages) {
		this.identityContextService = identityContextService;
		this.matrizRepository = matrizRepository;
		this.auditEvents = auditEvents;
		this.messages = messages;
	}

	@Override
	@Transactional
	public Matriz update(UUID matrizId, UpdateMatrizCommand command) {
		var actor = identityContextService.currentUser();

		Matriz matriz = matrizRepository.findById(matrizId)
				.orElseThrow(() -> new DomainException(messages.get("error.matriz.not.found")));

		if (command.name() != null && !command.name().isBlank()) {
			String name = command.name().trim();
			if (!Matriz.isValidName(name)) {
				throw new DomainException(messages.get("error.matriz.invalid.name"));
			}
			if (!name.equals(matriz.getName()) && matrizRepository.existsByName(name)) {
				throw new DomainException(messages.get("error.matriz.already.exists"));
			}
			matriz.setName(name);
		}
		if (command.status() != null) {
			matriz.setStatus(command.status());
		}
		matriz = matrizRepository.save(matriz);

		auditEvents.record("MATRIZ_UPDATED", actor.getId(), null, "SUCCESS",
				"{\"matrizId\":\"" + matriz.getId() + "\"}");
		return matriz;
	}
}
