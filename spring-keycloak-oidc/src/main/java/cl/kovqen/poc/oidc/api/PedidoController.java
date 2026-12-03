package cl.kovqen.poc.oidc.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de ejemplo. Los datos son ficticios: el foco es la seguridad, no el negocio. */
@RestController
public class PedidoController {

    public record Pedido(String id, String cliente, int totalClp) {
    }

    @GetMapping("/api/public/salud")
    public Map<String, String> salud() {
        return Map.of("estado", "ok");
    }

    @GetMapping("/api/yo")
    public Map<String, Object> yo(Authentication authentication) {
        return Map.of(
                "nombre", authentication.getName(),
                "roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList());
    }

    @GetMapping("/api/pedidos")
    public List<Pedido> listar() {
        return List.of(new Pedido("P-1001", "Cliente demo", 25_990), new Pedido("P-1002", "Cliente demo", 12_500));
    }

    @PostMapping("/api/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@RequestBody Pedido pedido) {
        return pedido;
    }
}
