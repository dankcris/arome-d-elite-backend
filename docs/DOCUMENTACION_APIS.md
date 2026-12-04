# Documentación de APIs — Arome d'elite
Base: `http://localhost:8080` · Swagger: `http://localhost:8080/swagger-ui.html` (botón *Authorize* → pegar el `accessToken`).
Autenticación: cabecera `Authorization: Bearer <accessToken>`.

## Auth
| Método | Ruta | Acceso | Cuerpo | Respuesta |
|---|---|---|---|---|
| POST | /api/auth/registro | público | `{nombre, correo, password}` | 200 `{accessToken, refreshToken, usuario}` · 409 correo repetido |
| POST | /api/auth/login | público | `{correo, password}` | 200 igual que registro · 401 |
| POST | /api/auth/refresh | público | `{refreshToken}` | 200 par nuevo · 401 |
| GET | /api/auth/me | autenticado | — | 200 usuario |

## Productos
| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/productos · /api/productos/{id} · /api/productos/slug/{slug} | público |
| POST | /api/productos | ADMIN |
| PUT | /api/productos/{id} | ADMIN |
| DELETE | /api/productos/{id} | ADMIN |

Cuerpo producto: `{nombre, marca, categoria, descripcion, precio, precio_oferta?, stock, imagen}`.

## Pedidos
| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/pedidos `{items:[{productoId, cantidad}]}` | autenticado |
| GET | /api/pedidos/mis-pedidos | autenticado |
| GET | /api/pedidos/{id} | dueño o ADMIN |
| PUT | /api/pedidos/{id}/cancelar | dueño (PENDIENTE) o ADMIN |
| GET | /api/pedidos | ADMIN |
| PATCH | /api/pedidos/{id}/estado `{estado}` | ADMIN |

## Contactos
| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/contactos `{nombre, correo, mensaje}` | público |
| GET | /api/contactos | ADMIN |
| DELETE | /api/contactos/{id} | ADMIN |

## Usuarios
| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/usuarios | ADMIN |
| PUT | /api/usuarios/{id}/rol `{rol}` | ADMIN |
| DELETE | /api/usuarios/{id} | ADMIN |

## Errores
```json
{ "estado": 400, "mensaje": "Datos inválidos", "errores": { "correo": "Correo no válido" } }
```
Códigos: 400 validación · 401 sin sesión/token inválido · 403 rol insuficiente · 404 no existe · 409 conflicto (correo repetido, stock).
