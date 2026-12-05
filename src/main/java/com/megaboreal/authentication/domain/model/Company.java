package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class Company {

	private Long id;
	private Headquarters headquarters;
	private String name;
	private String cnpj;
	private boolean active = true;
	private Instant createdAt;
	private Instant updatedAt;
}
