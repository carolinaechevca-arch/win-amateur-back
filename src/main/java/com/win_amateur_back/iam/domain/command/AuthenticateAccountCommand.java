package com.win_amateur_back.iam.domain.command;

import lombok.Builder;

@Builder
public record AuthenticateAccountCommand(
        String email,
        String password,
        String deviceId) {
}
