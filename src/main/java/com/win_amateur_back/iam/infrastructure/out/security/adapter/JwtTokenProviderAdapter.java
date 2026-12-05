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
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.win_amateur_back.iam.application.port.out.ITokenProviderPort;
import com.win_amateur_back.iam.domain.result.IssuedTokens;
import com.win_amateur_back.iam.domain.model.RefreshTokenReference;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;
import com.win_amateur_back.iam.infrastructure.out.security.mapper.JwtTokenMapper;
import com.win_amateur_back.iam.infrastructure.util.JwtConstants;

import io.vavr.control.Try;
import io.vavr.control.Option;

public class JwtTokenProviderAdapter implements ITokenProviderPort {
	private static final JOSEObjectType REFRESH_TYPE = new JOSEObjectType(JwtConstants.REFRESH_TOKEN_TYPE);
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
	public IssuedTokens issue(SessionTokenIdentity identity, LocalDateTime issuedAt) {
		String refreshToken = createRefreshToken(identity.sessionId());
		return JwtTokenMapper.toIssuedTokens(
				createAccessToken(identity, issuedAt),
				refreshToken,
				hash(refreshToken),
				accessTokenValidity.toSeconds(),
				issuedAt.plus(refreshTokenValidity));
	}

	@Override
	public Option<RefreshTokenReference> readRefreshToken(String refreshToken) {
		return Option.when(refreshToken.matches(JwtConstants.LEGACY_REFRESH_PATTERN),
						() -> JwtTokenMapper.toRefreshReference(Option.none(), hash(refreshToken)))
				.orElse(() -> readSignedRefreshSession(refreshToken)
						.map(sessionId -> JwtTokenMapper.toRefreshReference(Option.some(sessionId), hash(refreshToken))));
	}

	private String createAccessToken(SessionTokenIdentity identity, LocalDateTime issuedAt) {
		Instant issuedInstant = issuedAt.atZone(ZoneId.systemDefault()).toInstant();
		JWTClaimsSet claims = new JWTClaimsSet.Builder()
				.issuer(issuer)
				.subject(identity.userAccountId().toString())
				.issueTime(Date.from(issuedInstant))
				.expirationTime(Date.from(issuedInstant.plus(accessTokenValidity)))
				.jwtID(UUID.randomUUID().toString())
				.claim(JwtConstants.PERSON_ID_CLAIM, identity.personId().toString())
				.claim(JwtConstants.EMAIL_CLAIM, identity.email())
				.claim(JwtConstants.SESSION_ID_CLAIM, identity.sessionId().toString())
				.build();
		SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);

		return Try.run(() -> jwt.sign(new MACSigner(signingSecret)))
				.recoverWith(JOSEException.class,
						exception -> Try.failure(new IllegalStateException(JwtConstants.SIGNING_FAILURE_MESSAGE, exception)))
				.map(ignored -> jwt.serialize())
				.get();
	}

	private String createRefreshToken(UUID sessionId) {
		byte[] bytes = new byte[JwtConstants.REFRESH_TOKEN_BYTES];
		secureRandom.nextBytes(bytes);
		String nonce = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.HS256).type(REFRESH_TYPE).build();
		JWSObject refresh = new JWSObject(header, new Payload(
				sessionId + JwtConstants.REFRESH_PAYLOAD_SEPARATOR + nonce));
		return Try.run(() -> refresh.sign(new MACSigner(signingSecret)))
				.recoverWith(JOSEException.class, error -> Try.failure(
						new IllegalStateException(JwtConstants.REFRESH_SIGNING_FAILURE_MESSAGE, error)))
				.map(ignored -> refresh.serialize())
				.get();
	}

	private Option<UUID> readSignedRefreshSession(String refreshToken) {
		return Try.of(() -> JWSObject.parse(refreshToken))
				.filter(token -> REFRESH_TYPE.equals(token.getHeader().getType())
						&& JWSAlgorithm.HS256.equals(token.getHeader().getAlgorithm()))
				.filterTry(token -> token.verify(new MACVerifier(signingSecret)))
				.map(token -> token.getPayload().toString().split(JwtConstants.REFRESH_PAYLOAD_SEPARATOR))
				.flatMap(parts -> Try.of(() -> UUID.fromString(parts[0])))
				.toOption();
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
