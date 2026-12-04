package com.win_amateur_back.iam.infrastructure.out.mail.adapter;

import org.springframework.core.task.TaskExecutor;
import org.springframework.mail.javamail.JavaMailSender;

import com.win_amateur_back.iam.application.port.out.IActivationMailPort;
import com.win_amateur_back.iam.infrastructure.out.mail.mapper.ActivationMailMapper;
import com.win_amateur_back.iam.infrastructure.util.ActivationConstants;

import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class MailpitActivationMailAdapter implements IActivationMailPort {
    private final JavaMailSender sender;
    private final TaskExecutor executor;

    @Override
    public void sendCode(String email, String code) {
        Try.run(() -> executor.execute(() -> deliver(email, code)))
                .onFailure(error -> log.warn(ActivationConstants.MAIL_QUEUE_FULL));
    }

    private void deliver(String email, String code) {
        Try.run(() -> sender.send(ActivationMailMapper.toMessage(ActivationConstants.MAIL_FROM, email, code)))
                .onFailure(error -> log.warn(ActivationConstants.MAIL_DELIVERY_FAILED));
    }
}
