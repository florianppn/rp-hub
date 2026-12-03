package com.rphub.api.controller;

import com.rphub.api.dto.request.AdminUpdateCharacterRequest;
import com.rphub.api.dto.response.CharacterResponse;
import com.rphub.api.service.CharacterService;
import com.rphub.api.dto.request.CreateCharacterRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/player-characters")
public class CharacterController {

    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<CharacterResponse> getCharacters(
        Pageable pageable
    ) {
        return characterService.getCharacters(pageable);
    }

    @GetMapping("/{publicId}")
    @PreAuthorize("hasRole('ADMIN')")
    public CharacterResponse getCharacter(
        @PathVariable UUID publicId
    ) {
        return characterService.getCharacter(publicId);
    }

    @GetMapping("/me/{slot}")
    public CharacterResponse getMyCharacter(
        @PathVariable Integer slot,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return characterService.getMyCharacter(slot, UUID.fromString(jwt.getSubject()));
    }

    @GetMapping("/me")
    public List<CharacterResponse> getMyCharacters(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return characterService.getMyCharacters(UUID.fromString(jwt.getSubject()));
    }

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public CharacterResponse createMyCharacter(
        @Valid @RequestBody CreateCharacterRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return characterService.createCharacter(request, UUID.fromString(jwt.getSubject()));
    }

    @DeleteMapping("/{publicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCharacter(
        @PathVariable UUID publicId
    ) {
        characterService.deleteCharacter(publicId);
    }

    @PatchMapping("{publicId}")
    @PreAuthorize("hasRole('ADMIN')")
    public CharacterResponse updateCharacter(
        @PathVariable UUID publicId,
        @Valid @RequestBody AdminUpdateCharacterRequest request
    ) {
        return characterService.updateCharacter(request, publicId);
    }

}
