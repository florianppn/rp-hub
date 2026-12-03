package com.rphub.api.repository;

import com.rphub.api.entity.Character;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CharacterRepository extends JpaRepository<Character, Long> {

    Optional<Character> findByPublicId(UUID publicId);

    Optional<Character> findBySlotPositionAndUser_PublicId(Integer slotPosition, UUID userPublicId);

    List<Character> findByUser_PublicId(UUID userPublicId);

    long deleteByPublicId(UUID publicId);

    boolean existsByFirstNameAndLastName(String firstName, String lastName);

}
