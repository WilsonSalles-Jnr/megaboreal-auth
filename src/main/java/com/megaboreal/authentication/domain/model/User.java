package com.megaboreal.authentication.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class User {

	private Long id;
	private Headquarters headquarters;
	private Company company;
	private String name;
	private String email;
	private String passwordHash;
	private UserProfile profile = UserProfile.USER;
	private boolean active = true;
	private Instant createdAt;
	private Instant updatedAt;
}
