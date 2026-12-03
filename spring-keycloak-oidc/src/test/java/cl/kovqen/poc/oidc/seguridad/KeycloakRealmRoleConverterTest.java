package cl.kovqen.poc.oidc.seguridad;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakRealmRoleConverterTest {

    private final KeycloakRealmRoleConverter converter = new KeycloakRealmRoleConverter();

    @Test
    void convierteRolesDeRealmEnRolesDeSpring() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of("pedidos-leer", "offline_access")))
                .build();

        assertThat(converter.convert(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_pedidos-leer", "ROLE_offline_access");
    }

    @Test
    void sinClaimRealmAccessNoEntregaRoles() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").claim("sub", "abc").build();

        assertThat(converter.convert(jwt)).isEmpty();
    }
}
