package cl.kovqen.poc.oidc.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * La API es un "resource server": no maneja login ni contraseñas. Solo acepta tokens JWT emitidos por
 * Keycloak y decide qué puede hacer cada token según sus roles.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/public/**", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/pedidos/**").hasRole("pedidos-leer")
                        .requestMatchers(HttpMethod.POST, "/api/pedidos/**").hasRole("pedidos-escribir")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakAuthenticationConverter())))
                // API sin sesión ni cookies: cada petición trae su token, por eso CSRF no aplica.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter keycloakAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        // Nombre legible del usuario o del cliente en vez del "sub" (un UUID).
        converter.setPrincipalClaimName("preferred_username");
        return converter;
    }
}
