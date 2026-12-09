# Operaciones

Gestionamos el ciclo de viaje y las incidencias en el puerto 8083. Utilizamos las tablas `viajes` y `novedades` y consultamos los registros relacionados de usuarios, vehículos y catálogo en la base MySQL compartida.

| Alias público | Operación |
| --- | --- |
| `GET /api/v1/reservas` | Listado administrativo |
| `GET /api/v1/reservas/pendientes` | Solicitudes pendientes |
| `GET /api/v1/reservas/mis-viajes` | Viajes según usuario autenticado |
| `GET /api/v1/reservas/{id}` | Detalle administrativo |
| `POST /api/v1/reservas` | Crear solicitud como cliente |
| `PUT /api/v1/reservas/{id}` | Editar solicitud pendiente como administrador |
| `PUT /api/v1/reservas/{id}/asignar` | Asignación administrativa |
| `PUT /api/v1/reservas/{id}/estado` | Cambio de estado autorizado |
| `PUT /api/v1/reservas/{id}/calificar` | Calificación del cliente |
| `PUT /api/v1/reservas/{id}/cancelar` | Cancelación de viaje pendiente o asignado |
| `DELETE /api/v1/reservas/{id}` | Eliminar solicitud pendiente |
| `/api/v1/alertas` y `/api/v1/alertas/{id}` | Consulta, creación o eliminación de incidencias según permisos |
| `PUT /api/v1/alertas/{id}/resolver` | Resolución administrativa |

Las rutas internas son `/interno/operaciones/viajes` y `/interno/operaciones/novedades`. Validamos fechas futuras, origen y destino distintos, capacidad, disponibilidad y cambios de estado. Al finalizar o cancelar un viaje asignado se libera el vehículo según corresponda.

Al crear o editar una solicitud, `ViajeRequest` recibe `kmEstimados` con un mínimo de 0,1 km. `ViajeRepository.calcularCosto` consulta el precio del servicio activo y `ViajeService` registra el costo total y la distancia. La fórmula es `precioBase + precioPorKm * kmEstimados`.

Swagger: http://localhost:8083/swagger-ui/index.html

La configuración y los comandos de inicio se encuentran en el [README principal](../README.md).
