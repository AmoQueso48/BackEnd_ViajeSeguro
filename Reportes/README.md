# Reportes

Obtenemos indicadores acumulados a partir de la base MySQL compartida. El microservicio funciona en el puerto 8084 y es de consulta, con acceso reservado al administrador.

- Alias público: `GET /api/v1/analitica/indicadores`.
- Ruta interna: `GET /interno/reportes/indicadores`.
- Indicadores: vehículos por estado, utilización de flota, viajes por estado, pasajeros transportados, calificación promedio, incidencias, litros y costos de combustible, costos y estados de mantenimiento.

El servicio no genera facturas ni agrega los costos de viaje como ingresos.

Swagger: http://localhost:8084/swagger-ui/index.html

La configuración y los comandos de inicio se encuentran en el [README principal](../README.md).
