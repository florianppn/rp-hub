package com.rphub.api.controller;

import com.rphub.api.dto.request.CreateUserRequest;
import com.rphub.api.dto.response.UserResponse;
import com.rphub.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getUsers(
        Pageable pageable
    ) {
        return userService.getUsers(pageable);
    }

    @GetMapping("/{publicId}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUser(
        @PathVariable UUID publicId
    ) {
        return userService.getUser(publicId);
    }

    @GetMapping("/me")
    public UserResponse getMyUser(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return userService.getUser(UUID.fromString(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createUser(
        @Valid @RequestBody CreateUserRequest request
    ) {
        return userService.createUser(request);
    }

    @PatchMapping("/{publicId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivateUser(
        @PathVariable UUID publicId
    ) {
        userService.deactivateUser(publicId);
    }

    @PatchMapping("/me/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateMyUser(
        @AuthenticationPrincipal Jwt jwt
    ) {
        userService.deactivateUser(UUID.fromString(jwt.getSubject()));
    }

    @DeleteMapping("/{publicId}/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(
        @PathVariable UUID publicId
    ) {
        userService.deleteUser(publicId);
    }

}
