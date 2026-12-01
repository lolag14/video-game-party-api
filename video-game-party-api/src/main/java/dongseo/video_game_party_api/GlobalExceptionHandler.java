package dongseo.video_game_party_api;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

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

	private ResponseEntity<ErrorBody> reply(HttpStatus status, String message,
			HttpServletRequest request,
			List<ErrorBody.FieldMessage> fieldErrors) {
		return ResponseEntity.status(status)
				.body(ErrorBody.of(status, message,
						request.getRequestURI(), fieldErrors));
	}
}
