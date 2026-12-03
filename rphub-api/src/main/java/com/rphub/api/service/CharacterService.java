package com.rphub.api.service;

import com.rphub.api.dto.request.CreateCharacterRequest;
import com.rphub.api.dto.request.AdminUpdateCharacterRequest;
import com.rphub.api.dto.response.CharacterResponse;
import com.rphub.api.entity.Character;
import com.rphub.api.entity.User;
import com.rphub.api.exception.ConflictException;
import com.rphub.api.exception.ResourceNotFoundException;
import com.rphub.api.mapper.CharacterMapper;
import com.rphub.api.repository.CharacterRepository;
import com.rphub.api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CharacterService {

    private final CharacterRepository characterRepository;
    private final UserRepository userRepository;
    private final CharacterMapper characterMapper;

    public CharacterService(
        CharacterRepository characterRepository,
        UserRepository userRepository,
        CharacterMapper characterMapper
    ) {
        this.characterRepository = characterRepository;
        this.userRepository = userRepository;
        this.characterMapper = characterMapper;
    }

    @Transactional(readOnly=true)
    public Page<CharacterResponse> getCharacters(Pageable pageable) {
        return characterRepository.findAll(pageable).map(characterMapper::toResponse);
    }

    @Transactional(readOnly=true)
    public CharacterResponse getCharacter(UUID publicId) {
        Character playerCharacter = characterRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Personnage non trouvé avec l'ID : " + publicId));
        return characterMapper.toResponse(playerCharacter);
    }

    @Transactional(readOnly=true)
    public CharacterResponse getMyCharacter(Integer slot, UUID userPublicId) {
        Character player = characterRepository.findBySlotPositionAndUser_PublicId(slot, userPublicId)
                .orElseThrow(() ->
                        new ConflictException("Le joueur n'existe pas.")
                );
        return characterMapper.toResponse(player);
    }

    @Transactional(readOnly=true)
    public List<CharacterResponse> getMyCharacters(UUID userPublicId) {
        List<Character> players = characterRepository.findByUser_PublicId(userPublicId);
        return characterMapper.toListResponse(players);
    }

    public CharacterResponse createCharacter(CreateCharacterRequest request, UUID userPublicId) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur non trouvé avec l'ID : " + userPublicId)
                );
        if(characterRepository.existsByFirstNameAndLastName(request.firstName(), request.lastName())) {
            throw new ConflictException("Un personnage existe déjà avec ce prénom et ce nom : " +
                    request.firstName() + " " + request.lastName()
            );
        }
        Character character = characterRepository.save(characterMapper.createEntityFromRequest(user, request));
        return characterMapper.toResponse(character);
    }

    public void deleteCharacter(UUID publicId) {
        if(characterRepository.deleteByPublicId(publicId) == 0) {
            throw new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + publicId);
        }
    }

    public CharacterResponse updateCharacter(AdminUpdateCharacterRequest request, UUID publicId) {
        if(characterRepository.existsByFirstNameAndLastName(request.firstName(), request.lastName())) {
            throw new ConflictException("Un personnage existe déjà avec ce prénom et ce nom : " +
                    request.firstName() + " " + request.lastName()
            );
        }
        Character character = characterRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ConflictException("Personnage RP non trouvé avec l'ID : " + publicId));
        characterMapper.adminUpdateEntityFromRequest(character, request);
        return characterMapper.toResponse(character);
    }

}
