package dongseo.video_game_party_api;

import java.util.List;

public record CurrentAccountResponse(String username, List<String> authorities) {
}
