# ms-flota

Microservicio de flota de ViajeSeguro: vehiculos, combustible y mantencion.
Sigue el mismo estilo que ms-identidad (Paso 2): sin Lombok, misma base de
datos MySQL compartida (tabla por microservicio), JWT validado localmente.

## Como correrlo

1. Exporta las mismas variables que usas en ms-identidad (deben ser iguales
   en todos los microservicios):
   - `JWT_SECRET` (minimo 32 caracteres, el mismo valor en todos los servicios)
   - `DB_URL`, `DB_USER`, `DB_PASSWORD` (misma base `viajeseguro`)
2. `./mvnw spring-boot:run` (puerto 8082 por defecto, variable `server.port`)
3. Al arrancar por primera vez crea 3 vehiculos de demostracion si la tabla
   `vehiculos` esta vacia (controlado por `SEED_ENABLED`).
4. Swagger disponible en `http://localhost:8082/swagger-ui.html`.

## Rutas internas (las usa el Gateway, el frontend no las ve)

| Metodo | Ruta interna                         | Equivale a                     |
|--------|---------------------------------------|---------------------------------|
| GET    | /interno/flota/vehiculos               | listar vehiculos                |
| GET    | /interno/flota/vehiculos/disponibles   | disponibles y al dia            |
| GET    | /interno/flota/vehiculos/{id}          | detalle                         |
| POST   | /interno/flota/vehiculos               | crear                           |
| PUT    | /interno/flota/vehiculos/{id}          | editar                          |
| DELETE | /interno/flota/vehiculos/{id}          | eliminar                        |
| GET    | /interno/flota/combustible             | listar cargas                   |
| GET    | /interno/flota/combustible/{id}        | detalle                         |
| POST   | /interno/flota/combustible             | registrar carga                 |
| PUT    | /interno/flota/combustible/{id}        | corregir carga                  |
| DELETE | /interno/flota/combustible/{id}        | eliminar carga                  |
| GET    | /interno/flota/mantenimiento           | listar mantenciones             |
| GET    | /interno/flota/mantenimiento/{id}      | detalle                         |
| POST   | /interno/flota/mantenimiento           | programar mantencion            |
| PUT    | /interno/flota/mantenimiento/{id}      | editar/avanzar estado           |
| DELETE | /interno/flota/mantenimiento/{id}      | eliminar (solo si PROGRAMADO)   |

## Lo que cambia al pasar un vehiculo por mantencion

Al crear o editar una mantencion con estado `EN_TALLER`, el vehiculo pasa
automaticamente a `FUERA_DE_SERVICIO`. Al marcarla `REALIZADO`, el vehiculo
vuelve a `DISPONIBLE` y se actualizan su kilometraje y su proximo
mantenimiento con los datos de la mantencion.

## Simplificacion consciente

`eliminar()` de un vehiculo solo valida contra combustible y mantenciones
propias (no contra viajes, que ahora vive en otro microservicio). Si se
quiere blindar eso tambien, hay que consultar a ms-operaciones cuando exista.
