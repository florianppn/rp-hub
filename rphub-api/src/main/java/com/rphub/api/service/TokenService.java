package com.rphub.api.service;

import com.rphub.api.config.JwtProperties;
import com.rphub.api.dto.response.TokenResponse;
import com.rphub.api.entity.User;
import com.rphub.api.entity.Character;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;

    public TokenService(JwtEncoder jwtEncoder, JwtProperties properties) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
    }

    public TokenResponse generate(User user) {
        return generateToken(user, null);
    }

    public TokenResponse generate(User user, UUID characterPublicId) {
        return generateToken(user, characterPublicId.toString());
    }

    public TokenResponse generateToken(User user, String characterPublicId) {
        Instant now = Instant.now();

        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .subject(user.getPublicId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(properties.expirationSeconds()))
                .claim("role", user.getRole().name());

        if(characterPublicId != null && !characterPublicId.isBlank()) {
            claimsBuilder.claim("character", characterPublicId);
        }

        JwtClaimsSet claims = claimsBuilder.build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenResponse(token, "Bearer", properties.expirationSeconds());
    }

}