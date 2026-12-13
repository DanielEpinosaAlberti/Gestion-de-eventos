# Gestión de eventos — API con seguridad JWT (Ejercicio 03)

> Práctica realizada individualmente por **Daniel Espinosa** (práctica concebida como trabajo de grupo).

API REST de eventos, organizadores y participantes (Spring Boot 4.0.5, Java 25,
Gradle, Spring Data JPA, Flyway) con autenticación y autorización JWT,
preparada para ser consumida desde el cliente Angular.

## 1. Arrancar en local

Necesitas un **JDK 25**. Ejecuta los comandos desde la carpeta que contiene
`build.gradle`, siempre con el wrapper incluido:

```bash
bash gradlew test
bash gradlew bootRun --args='--spring.profiles.active=dev --server.address=127.0.0.1'
```

En Windows usa `.\\gradlew.bat`. El perfil `dev` usa H2 en memoria, aplica las
migraciones Flyway (`ddl-auto=validate`) y genera datos ficticios, además de
dos usuarios de demostración (solo en local):

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| `organizador_demo` | `Organizador123` | ORGANIZADOR |
| `participante_demo` | `Participante123` | PARTICIPANTE |

## 2. Seguridad JWT

- **Tokens JWT firmados (HS256, jjwt 0.12.5)** con `sub` (username), claim
  `roles`, `exp` (1 hora) y `jti` único. El filtro JWT
  (`config/JwtAuthenticationFilter`) valida firma, expiración y que el `jti`
  no esté revocado, y construye la `Authentication` desde
  `CustomUserDetailsService`.
- **Logout con revocación en servidor**: `POST /auth/logout` guarda el `jti` en
  la tabla `revoked_token` (persistente, con limpieza programada de caducados);
  reutilizar ese token devuelve 401.
- **Contraseñas con BCrypt** (`PasswordEncoder` en `SecurityConfig`). El secreto
  JWT se lee de la variable de entorno `JWT_SECRET` (mín. 32 bytes); el valor por
  defecto de `application.properties` es solo para desarrollo local.

### Endpoints de autenticación

| Método y ruta | Acceso | Descripción |
|---------------|--------|-------------|
| `POST /auth/register` | Público | Alta de usuario (201). Rol por defecto `PARTICIPANTE`; admite `ORGANIZADOR`. 409 si el username ya existe |
| `POST /auth/login` | Público | Devuelve `{token, tokenType: "Bearer", expiresIn, username, rol}`. 401 si las credenciales fallan |
| `GET /auth/me` | Autenticado | Usuario actual como DTO, sin contraseña |
| `POST /auth/logout` | Autenticado | Revoca el token enviado (204) |

Ejemplo de flujo:

```bash
# 1) Registro
curl -X POST http://127.0.0.1:8080/auth/register -H 'Content-Type: application/json' \
  -d '{"username":"alice01","password":"********","rol":"ORGANIZADOR"}'

# 2) Login (guardar el campo "token" de la respuesta)
curl -X POST http://127.0.0.1:8080/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"alice01","password":"********"}'

# 3) Peticiones con el token en la cabecera Authorization: Bearer <token>
curl http://127.0.0.1:8080/auth/me -H "Authorization: Bearer <token>"
curl http://127.0.0.1:8080/api/v1/eventos -H "Authorization: Bearer <token>"
```

### Roles y rutas protegidas

| Ruta | PARTICIPANTE | ORGANIZADOR |
|------|--------------|-------------|
| `POST /auth/register`, `POST /auth/login` | Público | Público |
| `OPTIONS /**` (preflight CORS) | Público | Público |
| `GET /auth/me`, `POST /auth/logout` | Autenticado | Autenticado |
| `GET /api/v1/eventos/**`, `/api/v1/organizadores`, `/api/v1/participantes` | Autenticado | Autenticado |
| `POST/PUT/DELETE /api/v1/eventos/**`, `/api/v1/organizadores/**`, `/api/v1/participantes/**` | **403** | Autorizado |

Las respuestas de error 401/403 (y 400/404/409 del resto de la API) usan el
formato común `ApiError` (`timestamp, status, error, message, path`).
Las entidades nunca se exponen: controladores y servicios trabajan con DTOs
validados con `@Valid`.

### CORS

Configurado en `SecurityConfig.corsConfigurationSource()` para el cliente Angular:
orígenes `http://localhost:4200` y `http://127.0.0.1:4200`, métodos
GET/POST/PUT/DELETE/OPTIONS y cabeceras `Authorization`/`Content-Type` permitidas.

## 3. Persistencia con Flyway

Los perfiles `dev`, `test` y `prod` usan `spring.jpa.hibernate.ddl-auto=validate`:
el esquema lo crean las migraciones y Hibernate solo lo valida.

- `src/main/resources/db/migration/V1__esquema_inicial.sql` — tablas
  `organizador`, `evento` y `participante` con secuencias, `UNIQUE` y FKs del modelo JPA.
- `src/main/resources/db/migration/V2__slice_seguridad_jwt.sql` — tablas `usuario`
  y `revoked_token` del slice de seguridad.
- `prod` toma la URL/credenciales de PostgreSQL y `JWT_SECRET` de variables de
  entorno (ver `application-prod.properties`).

## 4. Contrato OpenAPI

El contrato versionado vive en
`src/main/resources/static/api-docs/gestioneventos-v1.yaml`: declara todos los
endpoints (auth + slice de eventos/organizadores/participantes), el esquema
`bearerAuth` (JWT), los DTOs y las respuestas de error `ApiError`. La prueba
`OpenApiConformidadTest` y la de integración `SeguridadJwtIntegracionTest`
contrastan el contrato con el comportamiento real de la API.

## 5. Probar la API

```bash
bash gradlew test
```

La batería incluye los tests previos de servicios/repositorios/controladores
adaptados a la seguridad, tests de auth y del servicio JWT, y una prueba de
integración del flujo completo: registro → login → `me` → crear evento como
ORGANIZADOR (201), intento como PARTICIPANTE (403), sin token (401), logout y
reutilización del token revocado (401), además del preflight CORS.

Con la aplicación en marcha en `dev` (con los usuarios demo del apartado 1):

```bash
TOKEN=$(curl -s -X POST http://127.0.0.1:8080/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"organizador_demo","password":"Organizador123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
http GET http://127.0.0.1:8080/api/v1/eventos page==0 size==2 sort==id,asc "Authorization:Bearer $TOKEN"
```
