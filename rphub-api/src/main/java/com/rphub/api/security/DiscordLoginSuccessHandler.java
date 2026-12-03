package com.rphub.api.security;

import com.rphub.api.entity.User;
import com.rphub.api.exception.ResourceNotFoundException;
import com.rphub.api.repository.UserRepository;
import com.rphub.api.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class DiscordLoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final String callbackUrl;
    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    public DiscordLoginSuccessHandler(
        UserRepository userRepository,
        TokenService tokenService,
        @Value("${app.frontend.callback-url}") String callbackUrl
    ) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.callbackUrl = callbackUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            Authentication auth
    ) throws IOException {
        User user = userRepository.findByDiscordId(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable après connexion Discord"));

        String token = tokenService.generate(user).accessToken();

        String target = UriComponentsBuilder.fromUriString(callbackUrl)
                .fragment("token=" + token)
                .build().toUriString();

        redirectStrategy.sendRedirect(request, response, target);
    }
}
