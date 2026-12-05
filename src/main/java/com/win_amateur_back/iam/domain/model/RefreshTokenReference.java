package com.win_amateur_back.iam.domain.model;

import java.util.UUID;

import io.vavr.control.Option;
import lombok.Builder;

@Builder
public record RefreshTokenReference(Option<UUID> sessionId, String hash) {
}
