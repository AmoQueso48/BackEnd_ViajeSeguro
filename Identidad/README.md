# ms-identidad

Microservicio de identidad de ViajeSeguro (puerto **8081**): registro, login con
JWT, sesion actual, renovacion de token y mantenedor de usuarios (CRUD).
Spring Boot 3.4.3, Java 21, MySQL, Swagger.

Comparte la base de datos (`viajeseguro`) y la tabla `usuarios` con el backend
actual. El frontend NO llama directo a este servicio: entra por el gateway.

## Endpoints

| Alias en el gateway (lo que ve el front) | Ruta interna real | Quien puede |
|---|---|---|
| `POST /api/v1/acceso/register` | `/interno/identidad/auth/register` | publico (siempre crea CLIENTE) |
| `POST /api/v1/acceso/login` | `/interno/identidad/auth/login` | publico |
| `GET  /api/v1/acceso/me` | `/interno/identidad/auth/me` | usuario autenticado |
| `POST /api/v1/acceso/refresh` | `/interno/identidad/auth/refresh` | usuario autenticado |
| `GET  /api/v1/acceso/conductores` | `/interno/identidad/auth/conductores` | ADMIN |
| `GET  /api/v1/personas` | `/interno/identidad/usuarios` | ADMIN |
| `GET  /api/v1/personas/{id}` | `/interno/identidad/usuarios/{id}` | ADMIN |
| `POST /api/v1/personas` | `/interno/identidad/usuarios` | ADMIN |
| `PUT  /api/v1/personas/{id}` | `/interno/identidad/usuarios/{id}` | ADMIN |
| `DELETE /api/v1/personas/{id}` | `/interno/identidad/usuarios/{id}` | ADMIN |

## Reglas de negocio

- El registro publico ignora cualquier rol enviado: siempre crea un `CLIENTE`.
- Roles validos: `ADMIN`, `CLIENTE`, `CONDUCTOR`.
- El email es unico (409 si ya existe).
- Las contrasenas se guardan con BCrypt y nunca se devuelven.
- Un administrador no puede eliminar su propia cuenta ni cambiarse el rol.
- No se puede eliminar un usuario con viajes asociados (409).
- El token JWT lleva el email y el rol; ademas el rol del token debe coincidir con el de la base de datos.

## Variables de entorno

| Variable | Para que sirve |
|---|---|
| `JWT_SECRET` | **Obligatoria**, minimo 32 caracteres. Debe ser **la misma** en todos los servicios. |
| `DB_PASSWORD` | Clave de MySQL (por defecto vacia) |
| `DB_USER`, `DB_URL` | Usuario y URL de MySQL (por defecto `root` y `localhost:3306/viajeseguro`) |
| `DEMO_PASSWORD` | Clave de los usuarios de demostracion si la tabla esta vacia (por defecto `123456`, solo local) |

## Ejecutar

```powershell
cd ms-identidad
$env:JWT_SECRET="un-secreto-de-al-menos-32-caracteres"
$env:DB_PASSWORD="tu-clave-de-mysql"
.\mvnw.cmd spring-boot:run
```

- Swagger: http://localhost:8081/swagger-ui/index.html
- Pruebas (no necesitan MySQL, usan H2 en memoria): `.\mvnw.cmd test`

## Estructura

```
src/main/java/com/example/identidad/
    controller/   AuthController, UsuarioController (solo reciben y responden)
    service/      AuthService, UsuarioService (reglas de negocio)
    repository/   UsuarioRepository (acceso a MySQL)
    model/        Usuario, Roles
    dto/          objetos de entrada y salida (con validaciones)
    security/     JwtService, JwtAuthFilter, SecurityConfig
    exception/    ManejadorErrores (respuestas de error en JSON)
    config/       SwaggerConfig, DatosDemo
```
