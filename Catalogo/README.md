# Catálogo

Administramos los tipos de transporte y las tarifas en el puerto 8085, mediante la tabla `tipos_servicio`. Cada registro tiene código, nombre, descripción, precio base, precio por kilómetro y estado activo.

Los alias `/api/v1/servicios` y `/api/v1/tarifario` se dirigen al mismo recurso interno `/interno/catalogo/tipos-servicio`. Los usuarios autenticados pueden consultar los registros; la creación, edición y eliminación se reservan al administrador.

Al inicializar una tabla vacía con la carga demo habilitada, se crean los cuatro servicios SR001 a SR004. Operaciones consulta las tarifas de los servicios activos para calcular el costo estimado de cada nueva solicitud o edición.

Swagger: http://localhost:8085/swagger-ui/index.html

La configuración y los comandos de inicio se encuentran en el [README principal](../README.md).
