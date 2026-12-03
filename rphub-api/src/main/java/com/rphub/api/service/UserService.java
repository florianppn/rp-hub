package com.rphub.api.service;

import com.rphub.api.dto.request.CreateUserRequest;
import com.rphub.api.dto.response.UserResponse;
import com.rphub.api.entity.User;
import com.rphub.api.enums.Role;
import com.rphub.api.exception.ConflictException;
import com.rphub.api.mapper.UserMapper;
import com.rphub.api.repository.UserRepository;
import com.rphub.api.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(
        UserRepository userRepository,
        UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly=true)
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @Transactional(readOnly=true)
    public UserResponse getUser(UUID publicId) {
        User user = loadUser(publicId);
        return userMapper.toResponse(user);
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByDiscordId(request.discordId())) {
            throw new ConflictException(
                    "Un utilisateur existe déjà avec cet ID discord : " + request.discordId()
            );
        }
        User user = new User(request.discordId());
        return userMapper.toResponse(userRepository.save(user));
    }

    public void deactivateUser(UUID publicId) {
        User user = loadUser(publicId);
        user.setDiscordId("deleted-" + user.getPublicId());
        user.setRole(Role.PLAYER);
        user.setDeletedAt(Instant.now());
    }

    public void deleteUser(UUID publicId) {
        if (userRepository.deleteByPublicId(publicId) == 0) {
            throw new ConflictException("Identifiant incorrect.");
        }
    }

    private User loadUser(UUID publicId) {
        return userRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + publicId));
    }

}
