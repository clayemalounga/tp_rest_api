
package claye.malounga.tp_rest.security;

import claye.malounga.tp_rest.entity.User;
import claye.malounga.tp_rest.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CurrentUserAuthoritiesConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final UserRepository userRepository;

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        Long userId;

        // Récupération de l'identifiant depuis le JWT
        try {
            userId = Long.parseLong(jwt.getSubject());

        } catch (NumberFormatException | NullPointerException exception) {

            throw invalidToken();
        }

        // Recherche de l'utilisateur dans PostgreSQL
        User user = userRepository.findById(userId)
                .orElseThrow(this::invalidToken);

        // Vérification du rôle
        if (user.getRole() == null) {
            throw invalidToken();
        }

        // Transformation du rôle en autorité Spring Security
        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                )
        );
    }

    private OAuth2AuthenticationException invalidToken() {

        return new OAuth2AuthenticationException(
                new OAuth2Error(
                        OAuth2ErrorCodes.INVALID_TOKEN,
                        "Token invalide ou compte utilisateur inexistant",
                        null
                )
        );
    }
}
