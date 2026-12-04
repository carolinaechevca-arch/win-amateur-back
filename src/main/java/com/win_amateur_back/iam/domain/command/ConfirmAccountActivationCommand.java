package com.win_amateur_back.iam.domain.command;

import lombok.Builder;

@Builder
public record ConfirmAccountActivationCommand(String email, String code) {
}
