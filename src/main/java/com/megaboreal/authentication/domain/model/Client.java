package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class Client {

	private Long id;
	private String name;
	private String email;
	private String cpf;
	private String passwordHash;
	private String phone;
	private boolean active = true;
	private boolean emailVerified;
	private String verificationToken;
	private Instant verificationTokenExpiresAt;
	private String passwordResetToken;
	private Instant passwordResetTokenExpiresAt;
	private Instant createdAt;
	private Instant updatedAt;
}
