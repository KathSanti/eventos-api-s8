# ms-compras

Microservicio de **eventos y compras de entradas**. Su base de datos es **MySQL** (local con Docker, AWS RDS en la EC2).

[← Volver al README principal](../README.md)

## Endpoints

| Método | Ruta | Quién puede | Qué hace |
|---|---|---|---|
| GET | `/api/eventos` | Público | Eventos disponibles con nombre, fecha y precio |
| POST | `/api/eventos` | ADMIN | Crea un evento |
| POST | `/api/compras` | CLIENTE | Reserva entradas y devuelve el resumen de compra (`numeroResumen`) |
| GET | `/api/compras` | CLIENTE, ADMIN | Mis compras. Filtro opcional: `?evento=Rock Fest` |
| GET | `/api/compras/{numero}` | CLIENTE, ADMIN | Una compra. El cliente solo ve las suyas |
| DELETE | `/api/compras/{numero}` | ADMIN | Desactivado lógico: `activa = false` (no se borra) |
| GET | `/salud` | Público | Lo usa GitHub Actions después de desplegar |

## Seguridad en 4 capas

```text
  Petición con token
        │
        ▼
  1. API Gateway ........ ¿El token es válido? ..................... ✖ 401
        │ ✔
        ▼
  2. SecurityConfig ..... ¿Firma, emisor, audiencia y expiración? .. ✖ 401
        │ ✔
        ▼
  3. @PreAuthorize ...... ¿Tu rol (CLIENTE / ADMIN) puede? ......... ✖ 403
        │ ✔
        ▼
  4. CompraService ...... ¿La compra es tuya y está activa? ........ ✖ 403 / 404
        │ ✔
        ▼
  Respuesta
```

- El dueño de una compra es el `oid` del token (`UsuarioActual`), no el email del body.
- El **cliente** ve solo sus compras activas. El **admin** ve todas, también las desactivadas.

## Cómo correrlo en tu computador

```bash
# en la raíz del repo
cp .env.example .env            # completa ENTRA_ISSUER, ENTRA_JWKS_URI y ENTRA_AUDIENCE
docker compose up --build       # MySQL + ms-compras en http://localhost:8081
```

Para correrlo desde el IDE: `docker compose up -d mysql-compras` y luego ejecuta `MsComprasApplication`. Las variables se leen del `.env`.

## Tests

```bash
cd ms-compras
./mvnw clean verify
```

| Test | Qué revisa |
|---|---|
| `CompraServiceTest` | Total con precio de la BD, dueño = token, filtro por evento, compra ajena (403), desactivada (404 cliente / visible admin), evento no disponible (409) |
| `EventoServiceTest` | El catálogo no muestra eventos pasados, nombre repetido (409) |
| `MsComprasApplicationTests` | La aplicación completa levanta (H2 + valores falsos de Entra ID) |

## Dónde se engancha RabbitMQ (sprint semana 7)

En `CompraService.comprar(...)`, justo después de `compraRepository.save(...)`, hay un comentario `SPRINT SEMANA 7`. Ahí el productor enviará la boleta a la cola.
