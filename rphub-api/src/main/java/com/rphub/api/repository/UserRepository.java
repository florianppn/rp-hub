package com.rphub.api.repository;

import com.rphub.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPublicId(UUID publicId);

    Optional<User> findByDiscordId(String discordId);

    long deleteByPublicId(UUID publicId);

    boolean existsByDiscordId(String discordId);

}
