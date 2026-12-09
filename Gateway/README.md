# Gateway de ViajeSeguro

Centralizamos las peticiones REST del frontend en el puerto 8080. La configuración de `src/main/resources/application.yml` define diez alias públicos mediante `Path` y `RewritePath`, dirigidos a Identidad, Flota, Operaciones, Reportes y Catálogo. No utilizamos una ruta de respaldo al monolito.

El Gateway permite el origen local del frontend mediante CORS, define tiempos de espera y registra peticiones. Los permisos se verifican en los microservicios.

- Salud: http://localhost:8080/actuator/health
- Pruebas: dos casos en `GatewayRutasTest.java`, que comprueban las diez máscaras y la ausencia del respaldo al monolito.

El procedimiento de inicio y la tabla completa de alias se encuentran en el [README principal](../README.md).
