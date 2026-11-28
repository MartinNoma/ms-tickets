# ms-tickets — Cocina Capital

Microservicio de compra y validación de tickets. Spring Boot 4.2.0 · Java 21 · PostgreSQL · Flyway · JWT (HS256).

## Puertos

| Servicio        | App  | Postgres |
|-----------------|------|----------|
| ms-usuarios     | 8081 | 5433     |
| ms-promociones  | 8082 | 5434     |
| **ms-tickets**  | 8083 | 5435     |

## Levantar

```bash
docker compose up -d          # Postgres propio en 5435 (volumen data-tickets)
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Variables opcionales:
- `JWT_SECRET`: tiene que ser **el mismo** en los tres microservicios.
- `MS_PROMOCIONES_URL` (default `http://localhost:8082`).

## Cómo se conecta con los otros microservicios

- **ms-usuarios**: no hay llamada HTTP. ms-usuarios firma el JWT (`sub` = idUsuario, claim `rol`) y ms-tickets lo valida con la misma clave.
- **ms-promociones**: al comprar, `PromocionClient` hace `GET /api/promociones/{id}` reenviando el mismo header `Authorization` del cliente. Con esa respuesta se calculan y congelan los montos.

## Endpoints (`/api/tickets`)

| Método | Ruta           | Rol                      | Body                               |
|--------|----------------|--------------------------|------------------------------------|
| POST   | `/comprar`     | cliente                  | `{"idPromocion":1,"cantidadPersonas":2}` → 201 |
| GET    | `/mis-tickets` | cliente                  | —                                  |
| POST   | `/validar`     | personal / administrador | `{"codigoQr":"..."}`               |
| GET    | `/{id}`        | autenticado (un cliente solo ve sus tickets) | —              |

## Fórmulas

- `montoConsumoEstimado = cantidadPersonas × consumoPromedioPorPersona`
- `precioTicket = montoConsumoEstimado × 0.10`
- `montoDescuento = montoConsumoEstimado × porcentajeDescuento / 100` (queda fijo, no se recalcula)

## Errores

400 validación · 401 token inválido/ausente · 403 rol incorrecto · 404 promoción/ticket no encontrado · 409 ticket duplicado o ya utilizado · 503 ms-promociones no responde.

## Prueba rápida

```bash
# 1. Login en ms-usuarios (8081) con un usuario cliente → copiar el token
TOKEN="eyJ..."

# 2. Comprar
curl -X POST http://localhost:8083/api/tickets/comprar \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"idPromocion":1,"cantidadPersonas":2}'

# 3. Validar (con token de personal o administrador)
curl -X POST http://localhost:8083/api/tickets/validar \
  -H "Authorization: Bearer $TOKEN_PERSONAL" -H "Content-Type: application/json" \
  -d '{"codigoQr":"<codigoQr devuelto en el paso 2>"}'
```

## Pendiente (definido por el cliente más adelante)

- Política cuando la cuenta final es menor al descuento (no afecta al backend).
- Cancelación / no-show: no hay endpoint. El estado `VENCIDO` existe, pero sin lógica automática todavía.
