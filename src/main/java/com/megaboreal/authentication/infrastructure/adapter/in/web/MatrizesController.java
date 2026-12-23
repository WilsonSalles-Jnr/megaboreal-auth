package com.megaboreal.authentication.infrastructure.adapter.in.web;

import com.megaboreal.authentication.domain.model.RegisterMatrizCommand;
import com.megaboreal.authentication.domain.model.UpdateMatrizCommand;
import com.megaboreal.authentication.domain.port.in.ListMyMatrizesUseCase;
import com.megaboreal.authentication.domain.port.in.RegisterMatrizUseCase;
import com.megaboreal.authentication.domain.port.in.UpdateMatrizUseCase;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.MatrizResponse;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.RegisterMatrizRequest;
import com.megaboreal.authentication.infrastructure.adapter.in.web.dto.UpdateMatrizRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/matrizes")
public class MatrizesController {

	private final ListMyMatrizesUseCase listMyMatrizesUseCase;
	private final RegisterMatrizUseCase registerMatrizUseCase;
	private final UpdateMatrizUseCase updateMatrizUseCase;

	public MatrizesController(ListMyMatrizesUseCase listMyMatrizesUseCase,
			RegisterMatrizUseCase registerMatrizUseCase, UpdateMatrizUseCase updateMatrizUseCase) {
		this.listMyMatrizesUseCase = listMyMatrizesUseCase;
		this.registerMatrizUseCase = registerMatrizUseCase;
		this.updateMatrizUseCase = updateMatrizUseCase;
	}

	@GetMapping
	public List<MatrizResponse.MembershipView> list() {
		return listMyMatrizesUseCase.list().stream()
				.map(MatrizResponse.MembershipView::of)
				.toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public MatrizResponse register(@Valid @RequestBody RegisterMatrizRequest request) {
		var matriz = registerMatrizUseCase.register(
				new RegisterMatrizCommand(request.name(), request.planCode()));
		return MatrizResponse.of(matriz);
	}

	@PutMapping("/{matrizId}")
	@PreAuthorize("@authorizationService.hasPermission(authentication, 'matrizes:update', #matrizId)")
	public MatrizResponse update(@PathVariable UUID matrizId,
			@Valid @RequestBody UpdateMatrizRequest request) {
		return MatrizResponse.of(updateMatrizUseCase.update(matrizId,
				new UpdateMatrizCommand(request.name(), request.status())));
	}
}
