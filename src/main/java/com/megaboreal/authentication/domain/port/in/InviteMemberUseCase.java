package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Invitation;

import java.util.List;
import java.util.UUID;

public interface InviteMemberUseCase {

	Invitation invite(String email, String roleCode, List<UUID> matrizIds);
}
