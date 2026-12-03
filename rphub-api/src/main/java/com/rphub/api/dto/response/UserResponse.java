package com.rphub.api.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID publicId,
        String discordId,
        Instant createdAt,
        Instant updatedAt,
        Instant deleteAt
) {}
