package com.rphub.api.mapper;

import com.rphub.api.dto.request.CreateCharacterRequest;
import com.rphub.api.dto.request.AdminUpdateCharacterRequest;
import com.rphub.api.dto.response.CharacterResponse;
import com.rphub.api.entity.Character;
import com.rphub.api.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CharacterMapper {

    public CharacterResponse toResponse(Character player) {
        return loadResponse(player);
    }

    public List<CharacterResponse> toListResponse(List<Character> players) {
        return players.stream()
                .map(this::loadResponse)
                .toList();
    }

    public Character createEntityFromRequest(User user, CreateCharacterRequest request) {
        return new Character(
                user,
                request.firstName(),
                request.lastName(),
                request.dateOfBirth(),
                request.gender(),
                request.height(),
                request.slotPosition()
        );
    }

    public void adminUpdateEntityFromRequest(Character c, AdminUpdateCharacterRequest request) {
        if (request.firstName() != null) c.changeFirstName(request.firstName());
        if (request.lastName() != null) c.changeLastName(request.lastName());
        if (request.dateOfBirth() != null) c.changeDateOfBirth(request.dateOfBirth());
        if(request.gender() != null) c.changeGender(request.gender());
        if(request.height() != null) c.changeHeight(request.height());
        if(request.status() != null) c.changeStatus(request.status());
        if(request.slotPosition() != null) c.changeSlotPosition(request.slotPosition());
        if(request.hasStaffTools() != null) c.changeHasStaffTools(request.hasStaffTools());
    }

    private CharacterResponse loadResponse(Character player) {
        return new CharacterResponse(
                player.getFirstName(),
                player.getLastName(),
                player.getDateOfBirth(),
                player.getGender(),
                player.getHeight(),
                player.getStatus(),
                player.getCreatedAt(),
                player.getUpdatedAt()
        );
    }

}
