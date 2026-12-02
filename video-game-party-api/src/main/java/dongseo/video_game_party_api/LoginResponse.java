package dongseo.video_game_party_api;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {
}
