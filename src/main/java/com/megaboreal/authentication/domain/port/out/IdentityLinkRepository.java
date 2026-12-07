package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.IdentityLink;

import java.util.Optional;
import java.util.UUID;

public interface IdentityLinkRepository {

	Optional<IdentityLink> findByIssuerAndSubject(String issuer, String subject);

	IdentityLink save(IdentityLink identityLink);
}
