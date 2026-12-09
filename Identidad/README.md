# Identidad

Gestionamos el registro, la autenticación y el mantenedor de usuarios. El servicio funciona en el puerto 8081 y utiliza la tabla `usuarios`. Las contraseñas se almacenan mediante BCrypt y la autenticación utiliza JWT con roles ADMIN, CLIENTE y CONDUCTOR.

| Alias público | Operación |
| --- | --- |
| `POST /api/v1/acceso/register` | Registro de cliente |
| `POST /api/v1/acceso/login` | Inicio de sesión |
| `GET /api/v1/acceso/me` | Sesión actual |
| `POST /api/v1/acceso/refresh` | Renovación del token |
| `GET /api/v1/acceso/conductores` | Listado administrativo de conductores |
| `/api/v1/personas` y `/api/v1/personas/{id}` | CRUD administrativo |

Las rutas internas corresponden a `/interno/identidad/auth` y `/interno/identidad/usuarios`. El registro público asigna el rol CLIENTE. Validamos correos duplicados y protegemos la cuenta del administrador frente a la eliminación propia.

- Swagger: http://localhost:8081/swagger-ui/index.html
- Testing: 13 pruebas de autenticación, seguridad y usuarios en `IdentidadApiTest.java` con MockMvc y H2.

La configuración y los comandos de inicio se encuentran en el [README principal](../README.md).
