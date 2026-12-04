package com.win_amateur_back.iam.infrastructure.out.security.adapter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.win_amateur_back.iam.application.port.out.IActivationCodePort;
import com.win_amateur_back.iam.infrastructure.util.ActivationConstants;
import com.win_amateur_back.iam.infrastructure.util.JwtConstants;

import io.vavr.control.Option;
import io.vavr.control.Try;

public class HmacActivationCodeAdapter implements IActivationCodePort {
    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    public HmacActivationCodeAdapter(String secret) {
        key = Option.of(secret)
                .map(value -> value.getBytes(StandardCharsets.UTF_8))
                .filter(bytes -> bytes.length >= ActivationConstants.MINIMUM_KEY_BYTES)
                .map(bytes -> new SecretKeySpec(bytes, JwtConstants.HMAC_SHA_256))
                .getOrElseThrow(() -> new IllegalArgumentException(ActivationConstants.KEY_TOO_SHORT));
    }

    @Override
    public String generate() {
        return String.format(Locale.ROOT, ActivationConstants.CODE_FORMAT, random.nextInt(ActivationConstants.CODE_SPACE));
    }

    @Override
    public String fingerprint(UUID tokenId, String code) {
        String message = tokenId + ActivationConstants.CODE_SEPARATOR + code;
        return Try.of(() -> Mac.getInstance(JwtConstants.HMAC_SHA_256))
                .andThenTry(mac -> mac.init(key))
                .map(mac -> mac.doFinal(message.getBytes(StandardCharsets.UTF_8)))
                .map(HexFormat.of()::formatHex)
                .getOrElseThrow(cause -> new IllegalStateException(ActivationConstants.CODE_FINGERPRINT_FAILED, cause));
    }

    @Override
    public Boolean matches(UUID tokenId, String code, String fingerprint) {
        return MessageDigest.isEqual(
                fingerprint.getBytes(StandardCharsets.US_ASCII),
                fingerprint(tokenId, code).getBytes(StandardCharsets.US_ASCII));
    }
}
