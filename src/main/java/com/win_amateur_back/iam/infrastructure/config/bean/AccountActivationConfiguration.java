package com.win_amateur_back.iam.infrastructure.config.bean;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.win_amateur_back.iam.application.factory.AccountActivationFactory;
import com.win_amateur_back.iam.application.port.in.IAccountActivationServicePort;
import com.win_amateur_back.iam.application.port.out.IActivationCodePort;
import com.win_amateur_back.iam.application.port.out.IActivationMailPort;
import com.win_amateur_back.iam.application.port.out.IActivationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IActivationTransactionPort;
import com.win_amateur_back.iam.application.port.out.IRegistrationActivationNotifier;
import com.win_amateur_back.iam.application.usecase.AccountActivationUseCase;
import com.win_amateur_back.iam.domain.service.AccountActivationPolicy;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AccountActivationMapper;
import com.win_amateur_back.iam.infrastructure.out.mail.adapter.MailpitActivationMailAdapter;
import com.win_amateur_back.iam.infrastructure.out.persistence.adapter.JpaAccountActivationAdapter;
import com.win_amateur_back.iam.infrastructure.out.persistence.adapter.SpringActivationTransactionAdapter;
import com.win_amateur_back.iam.infrastructure.out.persistence.mapper.ActivationPersistenceMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.ActivationTokenJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.PersonJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserAccountJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserCredentialJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.security.adapter.HmacActivationCodeAdapter;
import com.win_amateur_back.iam.infrastructure.util.ActivationConstants;

import io.vavr.control.Try;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = ActivationConstants.ENABLED, havingValue = ActivationConstants.ENABLED_VALUE)
public class AccountActivationConfiguration {

    @Bean
    AccountActivationPolicy accountActivationPolicy(
            @Value(ActivationConstants.CODE_VALIDITY) Long validity,
            @Value(ActivationConstants.RESEND_DELAY) Long resendDelay,
            @Value(ActivationConstants.RESEND_WINDOW) Long resendWindow,
            @Value(ActivationConstants.MAXIMUM_SENDS) Long maximumSends,
            @Value(ActivationConstants.MAXIMUM_FAILURES) Short maximumFailures) {
        return new AccountActivationPolicy(Duration.ofSeconds(validity), Duration.ofSeconds(resendDelay),
                Duration.ofSeconds(resendWindow), maximumSends, maximumFailures);
    }

    @Bean
    IActivationCodePort activationCodePort(@Value(ActivationConstants.SECRET) String secret) {
        return new HmacActivationCodeAdapter(secret);
    }

    @Bean
    ThreadPoolTaskExecutor activationMailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix(ActivationConstants.MAIL_THREAD_PREFIX);
        executor.setCorePoolSize(ActivationConstants.MAIL_WORKERS);
        executor.setMaxPoolSize(ActivationConstants.MAIL_WORKERS);
        executor.setQueueCapacity(ActivationConstants.MAIL_QUEUE_CAPACITY);
        return executor;
    }

    @Bean
    JavaMailSender mailpitSender(
            @Value(ActivationConstants.MAILPIT_HOST) String host,
            @Value(ActivationConstants.MAILPIT_PORT) Integer port) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setDefaultEncoding(StandardCharsets.UTF_8.name());
        Properties smtp = sender.getJavaMailProperties();
        smtp.setProperty(ActivationConstants.SMTP_CONNECT_TIMEOUT, ActivationConstants.SMTP_TIMEOUT_MILLIS);
        smtp.setProperty(ActivationConstants.SMTP_READ_TIMEOUT, ActivationConstants.SMTP_TIMEOUT_MILLIS);
        smtp.setProperty(ActivationConstants.SMTP_WRITE_TIMEOUT, ActivationConstants.SMTP_TIMEOUT_MILLIS);
        return sender;
    }

    @Bean
    IActivationMailPort activationMailPort(JavaMailSender mailpitSender, ThreadPoolTaskExecutor activationMailExecutor) {
        return new MailpitActivationMailAdapter(mailpitSender, activationMailExecutor);
    }

    @Bean
    IActivationPersistencePort activationPersistencePort(
            PersonJpaRepository persons, UserAccountJpaRepository accounts,
            UserCredentialJpaRepository credentials, ActivationTokenJpaRepository tokens) {
        return new JpaAccountActivationAdapter(persons, accounts, credentials, tokens, new ActivationPersistenceMapper());
    }

    @Bean
    IActivationTransactionPort activationTransactionPort(PlatformTransactionManager transactionManager) {
        return new SpringActivationTransactionAdapter(new TransactionTemplate(transactionManager));
    }

    @Bean
    IAccountActivationServicePort accountActivationServicePort(
            IActivationPersistencePort persistence, IActivationTransactionPort transaction,
            IActivationCodePort codes, IActivationMailPort mail, AccountActivationPolicy policy) {
        return new AccountActivationUseCase(persistence, transaction, codes, mail,
                new AccountActivationFactory(codes, policy), policy, Clock.systemUTC());
    }

    @Bean
    IRegistrationActivationNotifier registrationActivationNotifier(IAccountActivationServicePort activation) {
        return email -> Try.run(() -> activation.requestCode(email))
                .onFailure(error -> log.warn(ActivationConstants.REGISTRATION_ACTIVATION_FAILED));
    }

    @Bean
    AccountActivationMapper accountActivationMapper() {
        return new AccountActivationMapper();
    }
}
