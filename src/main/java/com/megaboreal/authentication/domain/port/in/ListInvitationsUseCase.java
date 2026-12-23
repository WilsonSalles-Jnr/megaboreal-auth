package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Invitation;

import java.util.List;

public interface ListInvitationsUseCase {

	List<Invitation> list();
}
