# ms-reportes

Microservicio de solo lectura: un unico endpoint con el panel de indicadores
que antes vivia como `/metricas` dentro del backend monolitico, ahora
cruzando datos de flota, viajes, combustible, mantencion y novedades. Puerto
8084.

## Variables de entorno
`JWT_SECRET`, `DB_URL`, `DB_USER`, `DB_PASSWORD` (iguales a los demas
microservicios).

## Ruta interna

| Metodo | Ruta interna                     |
|--------|-----------------------------------|
| GET    | /interno/reportes/indicadores     |

Devuelve un unico objeto con conteos de vehiculos por estado, utilizacion de
flota, viajes por estado, pasajeros transportados, calificacion promedio,
novedades abiertas/resueltas, costo y litros de combustible, y costo y
conteo de mantenciones por estado.
