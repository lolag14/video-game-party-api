package dongseo.video_game_party_api;

import org.springframework.http.HttpStatus;

import java.util.List;

public record ErrorBody(
		int status, String error,
		String message, String path,
		List<FieldMessage> fieldErrors) {

	public record FieldMessage(String field, String message) {
	}

	public static ErrorBody of(HttpStatus status, String message, String path,
			List<FieldMessage> fieldErrors) {
		return new ErrorBody(status.value(),
				status.getReasonPhrase(),
				message, path, fieldErrors);
	}
}
