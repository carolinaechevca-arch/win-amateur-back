package com.win_amateur_back.iam.infrastructure.config.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.win_amateur_back.iam.infrastructure.util.ApiErrorConstants;
import com.win_amateur_back.iam.infrastructure.util.HttpConstants;
import com.win_amateur_back.iam.domain.exception.AccountDisabledException;
import com.win_amateur_back.iam.domain.exception.AccountLockedException;
import com.win_amateur_back.iam.domain.exception.DocumentAlreadyExistsException;
import com.win_amateur_back.iam.domain.exception.EmailAlreadyExistsException;
import com.win_amateur_back.iam.domain.exception.InvalidCredentialsException;
import com.win_amateur_back.iam.domain.exception.PasswordPolicyViolationException;
import com.win_amateur_back.iam.domain.exception.UnsupportedDocumentTypeException;
import com.win_amateur_back.iam.infrastructure.config.exception.response.ApiErrorResponse;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.ApiErrorMapper;

@RestControllerAdvice(basePackages = HttpConstants.HTTP_ADVICE_BASE_PACKAGE)
public class AccountRegistrationExceptionHandler {

	@ExceptionHandler(DocumentAlreadyExistsException.class)
	public ResponseEntity<ApiErrorResponse> handleDocumentAlreadyExists(
			DocumentAlreadyExistsException exception) {
		return buildResponse(
				HttpStatus.CONFLICT,
				ApiErrorConstants.DOCUMENT_ALREADY_EXISTS,
				exception.getMessage(),
				Map.of());
	}

	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ApiErrorResponse> handleEmailAlreadyExists(
			EmailAlreadyExistsException exception) {
		return buildResponse(
				HttpStatus.CONFLICT,
				ApiErrorConstants.EMAIL_ALREADY_EXISTS,
				exception.getMessage(),
				Map.of());
	}

	@ExceptionHandler(PasswordPolicyViolationException.class)
	public ResponseEntity<ApiErrorResponse> handlePasswordPolicyViolation(
			PasswordPolicyViolationException exception) {
		return buildResponse(
				HttpStatus.UNPROCESSABLE_CONTENT,
				ApiErrorConstants.PASSWORD_POLICY_VIOLATION,
				exception.getMessage(),
				Map.of(ApiErrorConstants.PASSWORD_FIELD, ApiErrorConstants.INVALID_PASSWORD_POLICY_MESSAGE));
	}

	@ExceptionHandler(UnsupportedDocumentTypeException.class)
	public ResponseEntity<ApiErrorResponse> handleUnsupportedDocumentType(
			UnsupportedDocumentTypeException exception) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				ApiErrorConstants.UNSUPPORTED_DOCUMENT_TYPE,
				exception.getMessage(),
				Map.of(ApiErrorConstants.DOCUMENT_TYPE_FIELD, ApiErrorConstants.UNSUPPORTED_DOCUMENT_TYPE_MESSAGE));
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(InvalidCredentialsException exception) {
		return buildResponse(HttpStatus.UNAUTHORIZED, ApiErrorConstants.INVALID_CREDENTIALS, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(AccountDisabledException.class)
	public ResponseEntity<ApiErrorResponse> handleAccountDisabled(AccountDisabledException exception) {
		return buildResponse(HttpStatus.FORBIDDEN, ApiErrorConstants.ACCOUNT_DISABLED, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(AccountLockedException.class)
	public ResponseEntity<ApiErrorResponse> handleAccountLocked(AccountLockedException exception) {
		return buildResponse(HttpStatus.LOCKED, ApiErrorConstants.ACCOUNT_LOCKED, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
		Map<String, String> fields = exception.getBindingResult()
				.getFieldErrors()
				.stream()
				.collect(Collectors.toMap(
						error -> error.getField(),
						error -> Optional.ofNullable(error.getDefaultMessage()).orElse(ApiErrorConstants.INVALID_FIELD_MESSAGE),
						(firstMessage, ignoredMessage) -> firstMessage,
						LinkedHashMap::new));

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				ApiErrorConstants.VALIDATION_ERROR,
				ApiErrorConstants.INVALID_REQUEST_FIELDS_MESSAGE,
				fields);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException exception) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				ApiErrorConstants.VALIDATION_ERROR,
				ApiErrorConstants.UNREADABLE_REQUEST_MESSAGE,
				Map.of());
	}

	private ResponseEntity<ApiErrorResponse> buildResponse(
			HttpStatus status,
			String code,
			String message,
			Map<String, String> fields) {
		return ResponseEntity.status(status).body(ApiErrorMapper.toResponse(code, message, fields, LocalDateTime.now()));
	}
}
