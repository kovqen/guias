# Spring Boot + Keycloak (OIDC): API protegida con roles

Guía de **Kovqen Soluciones** · artículo
[Cómo proteger una API Spring Boot con Keycloak (OIDC)](https://tech.kovqen.cl/blog/spring-security-keycloak-oidc).

Una API REST de pedidos que solo acepta tokens JWT emitidos por Keycloak y decide qué puede hacer cada
cliente según sus **roles de realm**.

| Probado con | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 (Spring Security 7) |
| Keycloak | 26.8.2 |
| Docker | 29 |

## Requisitos
- Java 21 y Docker. Maven no es necesario: el proyecto trae Maven Wrapper (`./mvnw`).

## Ejecutar

```sh
docker compose up -d            # Keycloak en http://localhost:8080 con el realm kovqen-demo importado
./mvnw spring-boot:run          # API en http://localhost:8081
```

Pedir un token (flujo *client credentials*) con el cliente de solo lectura:

```sh
TOKEN=$(curl -s -X POST http://localhost:8080/realms/kovqen-demo/protocol/openid-connect/token \
  -d grant_type=client_credentials -d client_id=demo-lector -d client_secret=solo-local-lector \
  | jq -r .access_token)

curl -i http://localhost:8081/api/pedidos -H "Authorization: Bearer $TOKEN"
```

## Resultado esperado

| Petición | Respuesta |
|---|---|
| `GET /api/public/salud` sin token | `200` |
| `GET /api/pedidos` sin token | `401` |
| `GET /api/pedidos` con `demo-lector` | `200` |
| `POST /api/pedidos` con `demo-lector` | `403` (no tiene `pedidos-escribir`) |
| `POST /api/pedidos` con `demo-escritor` (secreto `solo-local-escritor`) | `201` |
| Token alterado o de otra audiencia | `401` |

## Pruebas automáticas

```sh
./mvnw test
```

Verifican el conversor de roles y las reglas de acceso (401/403/200/201) sin levantar Keycloak.

## Estructura
- `seguridad/SecurityConfig.java`: reglas de acceso y resource server JWT.
- `seguridad/KeycloakRealmRoleConverter.java`: `realm_access.roles` → `ROLE_*`.
- `application.yml`: `issuer-uri` y audiencia exigida (`demo-api`).
- `keycloak/kovqen-demo-realm.json`: realm, roles, clientes y mapper de audiencia.

## Antes de producción
- Keycloak en modo `start` (no `start-dev`), con HTTPS, base de datos y credenciales reales fuera del repo.
- Secretos de clientes en un gestor de secretos; los de este repo son de ejemplo y solo funcionan en local.
- Tokens de vida corta y observabilidad de los rechazos `401/403`.

Licencia MIT (ver LICENSE en la raíz) · © Kovqen
