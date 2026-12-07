# Gateway ViajeSeguro

Unico punto de entrada del frontend (puerto **8080**). Traduce los alias que usa
el front a los microservicios reales. Spring Boot 3.4.3, Spring Cloud Gateway
2024.0.1, Java 21.

## Alias (sinonimos) y microservicios

El frontend nunca conoce los nombres reales ni las rutas internas.

| Alias que usa el frontend | Microservicio real (oculto) | Ruta interna real |
|---|---|---|
| `/api/v1/acceso/**` | identidad (8081) | `/interno/identidad/auth/**` |
| `/api/v1/personas/**` | identidad (8081) | `/interno/identidad/usuarios/**` |
| cualquier otra `/api/v1/**` | backend actual (8090) | sin cambios (ruta de respaldo) |

La ruta de respaldo permite migrar de a poco: lo que todavia no es un
microservicio sigue funcionando en el backend actual. Cada microservicio nuevo
agrega sus alias ARRIBA de esa ruta, en `application.yml`.

El gateway ademas resuelve CORS para el front (`http://localhost:5173`), define
timeouts y muestra en consola cada peticion:

```
POST /api/v1/acceso/login -> [identidad-acceso] http://localhost:8081/interno/identidad/auth/login -> HTTP 200
```

## Como ejecutarlo

```powershell
cd gateway
.\mvnw.cmd spring-boot:run
```

Pruebas: `.\mvnw.cmd test`. Salud: `http://localhost:8080/actuator/health`.

Variables opcionales: `MS_IDENTIDAD_URL`, `MONOLITO_URL`, `FRONTEND_URL`.
