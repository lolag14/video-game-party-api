package dongseo.video_game_party_api;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorBody> notFound(
			NotFoundException e, HttpServletRequest request) {
		return reply(HttpStatus.NOT_FOUND,
				e.getMessage(), request, List.of());
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorBody> wrongType(
			MethodArgumentTypeMismatchException e, HttpServletRequest request) {
		return reply(HttpStatus.BAD_REQUEST,
				"'" + e.getName() + "' has the wrong type", request, List.of());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorBody> badRequest(
			IllegalArgumentException e, HttpServletRequest request) {
		return reply(HttpStatus.BAD_REQUEST,
				e.getMessage(), request, List.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorBody> invalidFields(
			MethodArgumentNotValidException e, HttpServletRequest request) {
		List<ErrorBody.FieldMessage> fields = e.getBindingResult()
				.getFieldErrors().stream()
				.map(fieldError -> new ErrorBody.FieldMessage(
						fieldError.getField(), fieldError.getDefaultMessage()))
				.toList();
		return reply(HttpStatus.BAD_REQUEST,
				"request has invalid fields", request, fields);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorBody> unreadableBody(
			HttpMessageNotReadableException e, HttpServletRequest request) {
		return reply(HttpStatus.BAD_REQUEST,
				"request body is not valid JSON", request, List.of());
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ErrorBody> conflict(
			ConflictException e, HttpServletRequest request) {
		return reply(HttpStatus.CONFLICT,
				e.getMessage(), request, List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorBody> other(Exception e, HttpServletRequest request) {
		if (e instanceof ErrorResponse spring) {
			HttpStatus status = HttpStatus.valueOf(spring.getStatusCode().value());
			return reply(status, spring.getBody().getDetail(), request, List.of());
		}

		log.error("Unexpected error on {} {}", request.getMethod(),
				request.getRequestURI(), e);
		return reply(HttpStatus.INTERNAL_SERVER_ERROR,
				"unexpected server error", request, List.of());
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorBody> unauthorized(
			AuthenticationException e, HttpServletRequest request) {
		String message = "login required";
		if (e instanceof BadCredentialsException) {
			message = "wrong username or password";
		} else if (e instanceof InvalidBearerTokenException) {
			message = "token is invalid or expired";
		}
		return reply(HttpStatus.UNAUTHORIZED, message, request, List.of());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorBody> accessDenied(
			AccessDeniedException e, HttpServletRequest request) {
		return reply(HttpStatus.FORBIDDEN,
				"admin role required", request, List.of());
	}

	@ExceptionHandler(ForbiddenException.class)
	public ResponseEntity<ErrorBody> forbidden(
			ForbiddenException e, HttpServletRequest request) {
		return reply(HttpStatus.FORBIDDEN,
				e.getMessage(), request, List.of());
	}

	private ResponseEntity<ErrorBody> reply(HttpStatus status, String message,
			HttpServletRequest request,
			List<ErrorBody.FieldMessage> fieldErrors) {
		return ResponseEntity.status(status)
				.body(ErrorBody.of(status, message,
						request.getRequestURI(), fieldErrors));
	}
}
