package dongseo.video_game_party_api;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorBody> notFound(
			NotFoundException e, HttpServletRequest request) {
		return reply(HttpStatus.NOT_FOUND,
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
