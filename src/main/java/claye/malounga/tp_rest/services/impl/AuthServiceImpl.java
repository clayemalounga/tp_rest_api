package claye.malounga.tp_rest.services.impl;

import claye.malounga.tp_rest.dto.requests.LoginRequest;
import claye.malounga.tp_rest.dto.responses.AuthResponse;
import claye.malounga.tp_rest.entity.User;
import claye.malounga.tp_rest.repository.UserRepository;
import claye.malounga.tp_rest.services.Authservice;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements Authservice {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtEncoder jwtEncoder;

    @Value("${spring.app.jwt.ttl-seconds}")
    private long jwtTtlSeconds;


    // AUTHENTIFICATION
    @Override
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail()
                .strip()
                .toLowerCase(Locale.ROOT);

        // Recherche de l'utilisateur
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException(
                        "Email ou mot de passe incorrect"
                ));

        // Vérification du mot de passe
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException(
                    "Email ou mot de passe incorrect"
            );
        }

        // Génération du JWT
        String accessToken = generateToken(user);

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtTtlSeconds
        );
    }


    // GENERATION DU JWT
    @Override
    public String generateToken(User user) {

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "Un utilisateur enregistré est nécessaire"
            );
        }
        Instant issuedAt = Instant.now();

        Instant expiresAt = issuedAt.plusSeconds(jwtTtlSeconds);

        // Définition des informations du JWT
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("tp_rest_api")
                .subject(user.getId().toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();

        // Algorithme de signature HS256
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .build();

        // Encodage et signature
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}