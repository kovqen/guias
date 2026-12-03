package cl.kovqen.poc.oidc.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.kovqen.poc.oidc.seguridad.SecurityConfig;

/** Verifica las reglas de acceso sin levantar Keycloak: los tokens se simulan con jwt(). */
@WebMvcTest(PedidoController.class)
@Import(SecurityConfig.class)
class PedidoControllerSecurityTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    JwtDecoder jwtDecoder; // evita contactar a Keycloak durante la prueba

    @Test
    void elEndpointPublicoNoPideToken() throws Exception {
        mvc.perform(get("/api/public/salud")).andExpect(status().isOk());
    }

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());
    }

    @Test
    void conTokenPeroSinRolResponde403() throws Exception {
        mvc.perform(get("/api/pedidos").with(jwt())).andExpect(status().isForbidden());
    }

    @Test
    void conRolDeLecturaPuedeListar() throws Exception {
        mvc.perform(get("/api/pedidos").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_pedidos-leer"))))
                .andExpect(status().isOk());
    }

    @Test
    void conRolDeLecturaNoPuedeCrear() throws Exception {
        mvc.perform(post("/api/pedidos")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_pedidos-leer")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"P-1\",\"cliente\":\"x\",\"totalClp\":1000}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void conRolDeEscrituraPuedeCrear() throws Exception {
        mvc.perform(post("/api/pedidos")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_pedidos-escribir")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"P-1\",\"cliente\":\"x\",\"totalClp\":1000}"))
                .andExpect(status().isCreated());
    }
}
