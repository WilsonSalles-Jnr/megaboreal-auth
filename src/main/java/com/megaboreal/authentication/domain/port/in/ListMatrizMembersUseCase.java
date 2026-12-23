package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Membership;

import java.util.List;
import java.util.UUID;

public interface ListMatrizMembersUseCase {

	List<Membership> list(UUID matrizId);
}
