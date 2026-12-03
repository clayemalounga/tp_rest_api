
package claye.malounga.tp_rest.security;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityFilterConfig {

    private final  CustomUserDetailsService customUserDetailsService;

    // CONFIGURATION DU JWT CONVERTER
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter(
            CurrentUserAuthoritiesConverter authoritiesConverter) {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }

    // CONFIGURATION DE LA CHAINE DE SECURITE
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            CustomAuthenticationEntryPoint customAuthenticationEntryPoint,
            CustomAccessDeniedHandler customAccessDeniedHandler
    ) throws Exception {

        http
                // API REST STATELESS
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // DESACTIVER LES AUTHENTIFICATIONS NON UTILISEES
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // GESTION DES AUTORISATIONS
                .authorizeHttpRequests(auth -> auth

                        // DOCUMENTATION SWAGGER
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()

                        // AUTHENTIFICATION ET INSCRIPTION PUBLIQUES
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/register"
                        ).permitAll()

                        // CONSULTATION DES PRODUITS
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // CREATION, MODIFICATION ET SUPPRESSION DES PRODUITS
                        .requestMatchers(
                                "/api/products",
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        // GESTION DES UTILISATEURS
                        .requestMatchers(
                                "/api/users",
                                "/api/users/**"
                        ).hasRole("ADMIN")

                        // TOUTES LES AUTRES ROUTES
                        .anyRequest().authenticated()
                )

                // GESTION DES EXCEPTIONS DE SECURITE
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                customAuthenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                customAccessDeniedHandler
                        )
                )

                // OAUTH2 RESOURCE SERVER : VALIDATION DES JWT
                .oauth2ResourceServer(oauth2 -> oauth2

                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )

                        .authenticationEntryPoint(
                                customAuthenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                customAccessDeniedHandler
                        )
                );

        return http.build();
    }

    // AUTHENTIFICATION EMAIL / MOT DE PASSE
    @Bean
    public AuthenticationManager authenticationManager(
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(customUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }
}
