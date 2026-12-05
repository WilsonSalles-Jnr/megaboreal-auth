package com.megaboreal.authentication.domain.model;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

public record TokenKey(String keyId, RSAPrivateKey privateKey, RSAPublicKey publicKey) {
}
