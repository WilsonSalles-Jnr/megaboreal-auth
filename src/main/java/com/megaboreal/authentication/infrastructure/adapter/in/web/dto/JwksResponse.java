package com.megaboreal.authentication.infrastructure.adapter.in.web.dto;

import java.util.List;

public record JwksResponse(List<JwkDto> keys) {
}
