package com.rphub.api.mapper;

import com.rphub.api.dto.response.UserResponse;
import com.rphub.api.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getPublicId(),
                user.getDiscordId(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getDeletedAt()
        );
    }
}
