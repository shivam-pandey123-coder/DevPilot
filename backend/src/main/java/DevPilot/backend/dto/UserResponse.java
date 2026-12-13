package DevPilot.backend.dto;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String githubId,
        String githubUsername,
        String displayName ,
        String avatarUrl
) {


}
