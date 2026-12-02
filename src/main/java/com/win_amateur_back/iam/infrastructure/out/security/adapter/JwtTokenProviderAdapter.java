package com.win_amateur_back.iam.infrastructure.out.security.adapter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.win_amateur_back.iam.application.port.out.ITokenProviderPort;
import com.win_amateur_back.iam.domain.result.IssuedTokens;
import com.win_amateur_back.iam.infrastructure.out.security.mapper.JwtTokenMapper;
import com.win_amateur_back.iam.infrastructure.util.JwtConstants;

import io.vavr.control.Try;

public class JwtTokenProviderAdapter implements ITokenProviderPort {
	private final byte[] signingSecret;
	private final String issuer;
	private final Duration accessTokenValidity;
	private final Duration refreshTokenValidity;
	private final SecureRandom secureRandom = new SecureRandom();

	public JwtTokenProviderAdapter(
			String signingSecret,
			String issuer,
			Duration accessTokenValidity,
			Duration refreshTokenValidity) {
		this.signingSecret = signingSecret.getBytes(StandardCharsets.UTF_8);
		this.issuer = issuer;
		this.accessTokenValidity = accessTokenValidity;
		this.refreshTokenValidity = refreshTokenValidity;
	}

	@Override
	public IssuedTokens issue(UUID personId, UUID userAccountId, String email, LocalDateTime issuedAt) {
		String refreshToken = createRefreshToken();
		return JwtTokenMapper.toIssuedTokens(
				createAccessToken(personId, userAccountId, email, issuedAt),
				refreshToken,
				hash(refreshToken),
				accessTokenValidity.toSeconds(),
				issuedAt.plus(refreshTokenValidity));
	}

	private String createAccessToken(
			UUID personId,
			UUID userAccountId,
			String email,
			LocalDateTime issuedAt) {
		Instant issuedInstant = issuedAt.atZone(ZoneId.systemDefault()).toInstant();
		JWTClaimsSet claims = new JWTClaimsSet.Builder()
				.issuer(issuer)
				.subject(userAccountId.toString())
				.issueTime(Date.from(issuedInstant))
				.expirationTime(Date.from(issuedInstant.plus(accessTokenValidity)))
				.jwtID(UUID.randomUUID().toString())
				.claim(JwtConstants.PERSON_ID_CLAIM, personId.toString())
				.claim(JwtConstants.EMAIL_CLAIM, email)
				.build();
		SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);

		return Try.run(() -> jwt.sign(new MACSigner(signingSecret)))
				.recoverWith(JOSEException.class,
						exception -> Try.failure(new IllegalStateException(JwtConstants.SIGNING_FAILURE_MESSAGE, exception)))
				.map(ignored -> jwt.serialize())
				.get();
	}

	private String createRefreshToken() {
		byte[] bytes = new byte[JwtConstants.REFRESH_TOKEN_BYTES];
		secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private String hash(String token) {
		return Try.of(() -> MessageDigest.getInstance(JwtConstants.SHA_256))
				.recoverWith(NoSuchAlgorithmException.class,
						exception -> Try.failure(new IllegalStateException(JwtConstants.HASH_UNAVAILABLE_MESSAGE, exception)))
				.map(digest -> digest.digest(token.getBytes(StandardCharsets.UTF_8)))
				.map(HexFormat.of()::formatHex)
				.get();
	}
}
