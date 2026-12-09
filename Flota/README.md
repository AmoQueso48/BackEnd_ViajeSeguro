# Flota

Gestionamos vehículos, combustible y mantenimiento en el puerto 8082. Utilizamos las tablas `vehiculos`, `registros_combustible` y `mantenimientos`. Los mantenedores están reservados al rol ADMIN.

| Alias público | Ruta interna |
| --- | --- |
| `/api/v1/unidades` | `/interno/flota/vehiculos` |
| `/api/v1/abastecimiento` | `/interno/flota/combustible` |
| `/api/v1/revisiones` | `/interno/flota/mantenimiento` |

Los recursos permiten consultar, crear, actualizar y eliminar registros. También contamos con la consulta de vehículos disponibles y la alerta de mantenimiento según kilometraje. Los mantenimientos registran estados PROGRAMADO, EN_TALLER y REALIZADO. La eliminación está restringida a las revisiones programadas.

Swagger: http://localhost:8082/swagger-ui/index.html

La configuración y los comandos de inicio se encuentran en el [README principal](../README.md).
