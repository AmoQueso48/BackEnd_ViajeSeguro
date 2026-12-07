# ms-catalogo

Microservicio nuevo: catalogo de tipos de servicio con tarifa (precio base +
precio por km), tomado del documento de contexto del caso (SR001-SR004).
Puerto 8085.

## Rutas internas

| Metodo | Ruta interna                                  |
|--------|-------------------------------------------------|
| GET    | /interno/catalogo/tipos-servicio                 |
| GET    | /interno/catalogo/tipos-servicio/{id}            |
| POST   | /interno/catalogo/tipos-servicio                 |
| PUT    | /interno/catalogo/tipos-servicio/{id}            |
| DELETE | /interno/catalogo/tipos-servicio/{id}            |

GET es para CLIENTE, CONDUCTOR y ADMIN (todos necesitan ver las tarifas);
POST/PUT/DELETE son solo ADMIN.

## Por que existe

Resuelve, de forma literal, el "realizar una venta" / "reporte de ventas"
que pedia el profesor: ahora un viaje tiene un costo real
(precioBase + precioPorKm * kmEstimados), calculado por ms-operaciones al
crear o editar una solicitud, y ms-reportes suma ese costo en
`ingresoTotal`.
