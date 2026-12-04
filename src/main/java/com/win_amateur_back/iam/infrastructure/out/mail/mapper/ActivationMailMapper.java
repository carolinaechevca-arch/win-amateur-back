package com.win_amateur_back.iam.infrastructure.out.mail.mapper;

import org.springframework.mail.SimpleMailMessage;

import com.win_amateur_back.iam.infrastructure.util.ActivationConstants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ActivationMailMapper {
    public static SimpleMailMessage toMessage(String from, String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(ActivationConstants.MAIL_SUBJECT);
        message.setText(ActivationConstants.MAIL_BODY.formatted(code));
        return message;
    }
}
