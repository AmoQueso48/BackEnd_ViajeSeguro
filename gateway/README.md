# Gateway ViajeSeguro

Unico punto de entrada del frontend. Recibe las peticiones en el puerto **8080**
y las reenvia al microservicio correspondiente. Usa Spring Cloud Gateway
(Spring Boot 3.4.3, Spring Cloud 2024.0.1, Java 21).

## Como funciona

```
Frontend React (5173)  --->  Gateway (8080)  --->  ms-usuarios (8081)
   usa solo alias              traduce alias        ms-flota    (8082)
   /api/v1/...                 a servicio real      ms-viajes   (8083)
                                                    ms-reportes (8084)
```

El frontend nunca conoce los nombres reales de los microservicios, ni sus
puertos, ni sus rutas internas: solo usa los **alias** (sinonimos).

| Alias que usa el frontend              | Microservicio real (oculto) | Ruta interna real                    |
|----------------------------------------|-----------------------------|--------------------------------------|
| `/api/v1/auth/**`, `/api/v1/usuarios/**` | `ms-usuarios` (8081)      | `/ms-usuarios/api/v1/...`            |
| `/api/v1/vehiculos/**`                 | `ms-flota` (8082)           | `/ms-flota/api/v1/...`               |
| `/api/v1/viajes/**`, `/api/v1/novedades/**` | `ms-viajes` (8083)     | `/ms-viajes/api/v1/...`              |
| `/api/v1/reportes/**`                  | `ms-reportes` (8084)        | `/ms-reportes/api/v1/...`            |

Cada microservicio se publica con `server.servlet.context-path=/<su-nombre>`;
el filtro `PrefixPath` del gateway agrega ese prefijo al reenviar.

Ademas el gateway se encarga de:
- **CORS** para el frontend (`http://localhost:5173`, cambiable con `FRONTEND_URL`).
- **Timeouts** hacia los servicios (conexion 3 s, respuesta 30 s).
- **Registro en consola** de cada peticion: alias recibido -> ruta -> destino -> estado HTTP.
- `GET /actuator/health` para comprobar que esta arriba.

## Probar HOY con el backend actual (perfil `monolito`)

Todavia no existen los microservicios, asi que el perfil `monolito` envia todo
`/api/v1/**` al backend actual. El frontend no necesita ningun cambio, porque
su URL por defecto ya apunta a `http://localhost:8080/api/v1`.

**1. Backend actual en el puerto 8081** (PowerShell):

```powershell
cd BackEnd_ViajeSeguro
$env:SERVER_PORT="8081"
$env:SPRING_PROFILES_ACTIVE="mysql"      # si usan MySQL
$env:JWT_SECRET="un-secreto-de-al-menos-32-caracteres"
.\mvnw.cmd spring-boot:run
```

**2. Gateway** (otra terminal):

```powershell
cd Gateway_ViajeSeguro
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=monolito"
```

En Linux o Mac: `./mvnw spring-boot:run -Dspring-boot.run.profiles=monolito`

**3. Frontend** (como siempre): `npm run dev`

### Como comprobar que funciona

(En PowerShell usa `curl.exe` en vez de `curl`.)

1. Salud: `curl http://localhost:8080/actuator/health` -> `{"status":"UP"}`
2. Ruta hacia el backend: `curl -i http://localhost:8080/api/v1/vehiculos`
   -> responde el backend con 401 o 403 (no hay token), lo que prueba que el gateway llego a el.
3. CORS:
   `curl -i -X OPTIONS http://localhost:8080/api/v1/auth/login -H "Origin: http://localhost:5173" -H "Access-Control-Request-Method: POST"`
   -> 200 con `Access-Control-Allow-Origin: http://localhost:5173`
4. Desde el frontend, inicia sesion. En la consola del gateway debe aparecer algo como:
   `POST /api/v1/auth/login -> [monolito-actual] http://localhost:8081/api/v1/auth/login -> HTTP 200`
5. Pruebas del gateway: `.\mvnw.cmd test`

## Modo microservicios (el predeterminado)

Sin perfil, el gateway usa las 4 rutas de `application.yml`. Cada microservicio
debe usar su puerto y su `context-path` de la tabla. Si alguno no esta
encendido, el gateway responde 503 para sus alias.

Las URLs se pueden cambiar sin tocar el codigo: `MS_USUARIOS_URL`,
`MS_FLOTA_URL`, `MS_VIAJES_URL`, `MS_REPORTES_URL`.

## Estructura

```
src/main/java/com/example/gateway/
    GatewayApplication.java          arranque
    RegistroPeticionesFilter.java    registro de alias -> destino
src/main/resources/
    application.yml                  rutas (alias), CORS, timeouts
    application-monolito.yml         perfil para probar con el backend actual
src/test/java/com/example/gateway/
    GatewayRutasTest.java            comprueba que existen las 4 rutas
```
