package com.megaboreal.authentication.domain.port.in;

import com.megaboreal.authentication.domain.model.Membership;

public interface AcceptInvitationUseCase {

	Membership accept(String token);
}
