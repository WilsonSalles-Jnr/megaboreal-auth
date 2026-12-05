package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class Headquarters {

	private Long id;
	private String name;
	private String cnpj;
	private Plan plan;
	private boolean active = true;
	private Instant createdAt;
	private Instant updatedAt;
}
