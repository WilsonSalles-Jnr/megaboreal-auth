package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.TokenKey;

import java.util.List;
import java.util.Optional;

public interface TokenKeyProvider {

	TokenKey currentSigningKey();

	List<TokenKey> allKeys();

	Optional<TokenKey> findByKeyId(String keyId);
}
