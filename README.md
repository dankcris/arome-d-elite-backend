# Arome d'elite — Backend (Evaluación Parcial 3, DSY1104)

API REST con **Spring Boot 3.3**, **Spring Data JPA**, **Spring Security + JWT (jjwt)** y documentación **Swagger (springdoc)**.
Frontend: repositorio `Arome-d-elite` (Next.js).

## Requisitos
- Java 17 o superior y Maven 3.9+ (o IntelliJ / VS Code con soporte Maven).

## Ejecutar
```bash
mvn spring-boot:run
```
- API: http://localhost:8080
- **Swagger:** http://localhost:8080/swagger-ui.html (botón *Authorize* para pegar el token JWT)
- Base de datos: H2 en archivo `./data/arome` (no hay que instalar nada). Se crea sola.
- MySQL (opcional): crear la base `CREATE DATABASE arome CHARACTER SET utf8mb4;` y ejecutar
  `mvn spring-boot:run -Dspring-boot.run.profiles=mysql` (usuario y clave en `application-mysql.properties` o variables `DB_USUARIO` y `DB_CLAVE`).

La primera vez se cargan 5 perfumes y 2 usuarios:

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@aromedelite.cl | Admin123! |
| CLIENTE | cliente@aromedelite.cl | Cliente123! |

## Configuración (`application.properties`)
| Propiedad | Descripción |
|---|---|
| `app.jwt.secret` | secreto de firma (mínimo 32 caracteres). En producción usar la variable `JWT_SECRET` |
| `app.jwt.access-minutos` | duración del access token (30) |
| `app.jwt.refresh-dias` | duración del refresh token (7) |
| `app.cors.origenes` | origen permitido del frontend (`http://localhost:3000`) |

## Endpoints
| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/registro` | público (crea CLIENTE) |
| POST | `/api/auth/login` | público |
| POST | `/api/auth/refresh` | público (con refresh token) |
| GET | `/api/auth/me` | autenticado |
| GET | `/api/productos`, `/api/productos/{id}`, `/api/productos/slug/{slug}` | público |
| POST / PUT / DELETE | `/api/productos`, `/api/productos/{id}` | ADMIN |
| POST | `/api/pedidos` | autenticado (descuenta stock) |
| GET | `/api/pedidos/mis-pedidos` | autenticado |
| GET | `/api/pedidos/{id}` | dueño o ADMIN |
| PUT | `/api/pedidos/{id}/cancelar` | dueño (si está pendiente) o ADMIN (repone stock) |
| GET | `/api/pedidos` | ADMIN |
| PATCH | `/api/pedidos/{id}/estado` | ADMIN |
| POST | `/api/contactos` | público |
| GET / DELETE | `/api/contactos`, `/api/contactos/{id}` | ADMIN |
| GET / PUT / DELETE | `/api/usuarios`, `/api/usuarios/{id}/rol`, `/api/usuarios/{id}` | ADMIN |

Errores: siempre JSON `{ "estado": 409, "mensaje": "...", "errores": { "campo": "detalle" } }`.

## Estructura
```
config/       SecurityConfig (JWT, CORS, rutas), OpenApiConfig (Swagger), DatosIniciales (datos de ejemplo)
security/     JwtService (generar/verificar tokens), JwtFilter (lee el token en cada petición)
model/        Usuario, Producto, Pedido, ItemPedido, Contacto, enums Rol y EstadoPedido
repository/   interfaces Spring Data JPA
dto/          objetos de entrada/salida con validaciones (@NotBlank, @Email, @Positive...)
service/      AuthService, ProductoService, PedidoService (lógica de negocio)
controller/   Auth, Producto, Pedido, Contacto, Usuario
exception/    ApiException + GlobalExceptionHandler
```

## Pruebas
```bash
mvn test
```
- `JwtServiceTest`: generación, tipo de token, firma inválida, token vencido.
- `PedidoServiceTest` (Mockito): stock, precio de oferta, cancelación con reposición de stock.
- `ApiIntegracionTest` (integración con MockMvc): 401 sin token, 403 con rol insuficiente, CRUD de admin, login, refresh.

## Ejemplo con curl
```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
     -d '{"correo":"admin@aromedelite.cl","password":"Admin123!"}'
curl http://localhost:8080/api/productos
curl -X DELETE http://localhost:8080/api/productos/5 -H "Authorization: Bearer <accessToken>"
```
