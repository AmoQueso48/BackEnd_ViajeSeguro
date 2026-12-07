# ms-operaciones

Microservicio de operaciones de ViajeSeguro: viajes y novedades. Puerto 8083,
mismo estilo que ms-identidad y ms-flota (sin Lombok, MySQL compartida, JWT
validado localmente).

## Variables de entorno (iguales en todos los microservicios)
`JWT_SECRET`, `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Rutas internas (las usa el Gateway)

| Metodo | Ruta interna                                   |
|--------|--------------------------------------------------|
| GET    | /interno/operaciones/viajes                       |
| GET    | /interno/operaciones/viajes/pendientes            |
| GET    | /interno/operaciones/viajes/mis-viajes            |
| GET    | /interno/operaciones/viajes/{id}                  |
| POST   | /interno/operaciones/viajes                       |
| PUT    | /interno/operaciones/viajes/{id}                  |
| PUT    | /interno/operaciones/viajes/{id}/asignar          |
| PUT    | /interno/operaciones/viajes/{id}/estado           |
| PUT    | /interno/operaciones/viajes/{id}/calificar        |
| PUT    | /interno/operaciones/viajes/{id}/cancelar         |
| DELETE | /interno/operaciones/viajes/{id}                  |
| GET    | /interno/operaciones/novedades                    |
| GET    | /interno/operaciones/novedades/{id}                |
| POST   | /interno/operaciones/novedades                    |
| PUT    | /interno/operaciones/novedades/{id}/resolver      |
| DELETE | /interno/operaciones/novedades/{id}               |

## La "devolucion" del caso: cancelar un viaje ya asignado

`PUT .../viajes/{id}/cancelar` ahora funciona en dos escenarios: una solicitud
`PENDIENTE` (como antes) o un viaje ya `ASIGNADO`. En el segundo caso libera el
vehiculo (vuelve a `DISPONIBLE`) y lo puede hacer el cliente dueno o un ADMIN,
no solo el cliente. Es la pieza que responde a "realizar una devolucion".

## Nuevo en Novedad
Ahora tiene estado (`ABIERTA` / `RESUELTA`) y una resolucion, con su propio
endpoint `PUT .../resolver` (antes solo se podia crear y eliminar).

## Simplificacion consciente
`editarSolicitud` solo permite corregir una solicitud mientras esta
`PENDIENTE` (antes de asignar vehiculo/conductor), igual que el resto de las
reglas de negocio que ya traia tu Parcial 3.
