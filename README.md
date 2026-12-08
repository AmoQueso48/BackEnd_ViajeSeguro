# ViajeSeguro – SmartRoute | Backend

**Equipo:** PeakPulse  
**Integrantes:** Valentín y Lucas  
**Evaluación:** Examen Final Transversal – Desarrollo Fullstack II (DSY1104)

## Descripción

En esta versión de ViajeSeguro ampliamos la aplicación desarrollada durante el semestre. Separamos el backend en cinco microservicios y un Gateway para gestionar usuarios, vehículos, viajes, incidencias, tipos de servicio y reportes. El frontend React consume las API REST mediante los alias del Gateway.

La implementación del transversal es local. Los servicios se ejecutan de manera independiente y comparten la base de datos MySQL `viajeseguro`.

## Tecnologías

- Java 21, Spring Boot 3.4.3 y Maven Wrapper.
- Spring Cloud Gateway 2024.0.1 para el enrutamiento y CORS.
- Spring Data JPA, Hibernate y MySQL para la persistencia.
- Spring Security, JWT y BCrypt para la autenticación y autorización.
- Springdoc OpenAPI / Swagger para la documentación de API.
- JUnit 5, MockMvc y H2 en las pruebas de identidad.

## Estructura del backend

| Proyecto | Puerto | Responsabilidad |
| --- | --- | --- |
| `Gateway` | 8080 | Entrada del frontend y traducción de rutas. |
| `Identidad` | 8081 | Registro, inicio de sesión, renovación de JWT y CRUD de usuarios. |
| `Flota` | 8082 | Vehículos, combustible y mantenimiento. |
| `Operaciones` | 8083 | Solicitud, asignación, ejecución, cancelación y calificación de viajes; incidencias. |
| `Reportes` | 8084 | Indicadores acumulados de viajes, flota, costos operativos e incidencias. |
| `Catalogo` | 8085 | CRUD de tipos de servicio y tarifas. |

En los microservicios organizamos los controladores, servicios, repositorios, entidades y DTO en paquetes separados. Los controladores reciben las peticiones HTTP, los servicios aplican las reglas de negocio y los repositorios permiten acceder a los registros mediante JPA. El Gateway no necesita una conexión propia a MySQL.

```text
Frontend React (5173)
        |
Gateway (8080)
        |
Identidad | Flota | Operaciones | Reportes | Catalogo
  8081      8082       8083         8084       8085
        |
MySQL compartido (3306)
```

## Requisitos e instalación local

Se requiere JDK 21, MySQL Server en ejecución y conexión a internet para descargar las dependencias de Maven en el primer arranque. MySQL Workbench y Postman son herramientas opcionales para consultar la base y probar las API. Maven Wrapper está incluido en cada proyecto.

Comprobamos la versión de Java:

```bash
java -version
javac -version
```

Creamos o seleccionamos la base de datos desde MySQL:

```sql
CREATE DATABASE IF NOT EXISTS viajeseguro;
USE viajeseguro;
```

Las entidades utilizan `spring.jpa.hibernate.ddl-auto=update` para crear o actualizar las tablas al iniciar. Antes de utilizar una base de una evaluación anterior, recomendamos respaldarla.

### Configuración de variables de entorno

Los cinco microservicios deben utilizar las mismas credenciales de MySQL y el mismo secreto JWT (mínimo 32 caracteres). El Gateway utiliza direcciones locales por defecto. Las claves se configuran en el entorno de ejecución y no forman parte del repositorio.

| Variable | Uso |
| --- | --- |
| `DB_USER` | Usuario MySQL; por defecto `root`. |
| `DB_PASSWORD` | Contraseña MySQL; por defecto vacía. |
| `DB_URL` | URL JDBC de la base `viajeseguro` en el puerto 3306. |
| `JWT_SECRET` | Secreto compartido por los cinco microservicios. |
| `JWT_EXPIRATION` | Vigencia del token en milisegundos en Identidad; por defecto 3600000. |
| `DEMO_PASSWORD` | Contraseña de las cuentas demo de Identidad al inicializar una tabla vacía. |
| `SEED_ENABLED` | Activa o desactiva la carga de datos de Flota y Catálogo. |
| `FRONTEND_URL` | Origen permitido por el Gateway; por defecto `http://localhost:5173`. |

### Windows (PowerShell)

Desde la raíz del backend, configuramos las variables una sola vez:

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD=Read-Host "Contraseña de MySQL"
$env:DB_URL="jdbc:mysql://localhost:3306/viajeseguro?serverTimezone=America/Santiago&allowPublicKeyRetrieval=true&useSSL=false"
$env:JWT_SECRET=[Guid]::NewGuid().ToString("N") + [Guid]::NewGuid().ToString("N")
$env:DEMO_PASSWORD=Read-Host "Contraseña para nuevas cuentas de demostración"
```

Ejecutamos cada comando desde esa misma terminal, esperando que el servicio anterior termine de iniciar:

```powershell
Start-Process powershell -WorkingDirectory "$PWD\Identidad" -ArgumentList '-NoExit','-Command','.\mvnw.cmd spring-boot:run'
Start-Process powershell -WorkingDirectory "$PWD\Flota" -ArgumentList '-NoExit','-Command','.\mvnw.cmd spring-boot:run'
Start-Process powershell -WorkingDirectory "$PWD\Catalogo" -ArgumentList '-NoExit','-Command','.\mvnw.cmd spring-boot:run'
Start-Process powershell -WorkingDirectory "$PWD\Operaciones" -ArgumentList '-NoExit','-Command','.\mvnw.cmd spring-boot:run'
Start-Process powershell -WorkingDirectory "$PWD\Reportes" -ArgumentList '-NoExit','-Command','.\mvnw.cmd spring-boot:run'
Start-Process powershell -WorkingDirectory "$PWD\Gateway" -ArgumentList '-NoExit','-Command','.\mvnw.cmd spring-boot:run'
```

### macOS / Linux (Bash o Zsh)

Desde la raíz del backend, configuramos las variables en una misma sesión:

```bash
export DB_USER=root
printf 'Contraseña de MySQL: '; stty -echo; read -r DB_PASSWORD; stty echo; printf '\n'
export DB_PASSWORD
export DB_URL='jdbc:mysql://localhost:3306/viajeseguro?serverTimezone=America/Santiago&allowPublicKeyRetrieval=true&useSSL=false'
export JWT_SECRET="$(openssl rand -hex 32)"
printf 'Contraseña para nuevas cuentas demo: '; stty -echo; read -r DEMO_PASSWORD; stty echo; printf '\n'
export DEMO_PASSWORD
mkdir -p logs
```

Ejecutamos las siguientes líneas de una en una, comprobando el inicio de cada servicio en su archivo de log antes de continuar:

```bash
(cd Identidad && exec sh ./mvnw spring-boot:run) > logs/identidad.log 2>&1 &
(cd Flota && exec sh ./mvnw spring-boot:run) > logs/flota.log 2>&1 &
(cd Catalogo && exec sh ./mvnw spring-boot:run) > logs/catalogo.log 2>&1 &
(cd Operaciones && exec sh ./mvnw spring-boot:run) > logs/operaciones.log 2>&1 &
(cd Reportes && exec sh ./mvnw spring-boot:run) > logs/reportes.log 2>&1 &
(cd Gateway && exec sh ./mvnw spring-boot:run) > logs/gateway.log 2>&1 &
```

Por ejemplo, `tail -f logs/identidad.log` permite comprobar el arranque de Identidad. Se puede salir de la lectura del log con Ctrl+C sin detener el servicio. Los procesos de fondo pueden consultarse con `jobs -l` y detenerse con `kill %1`, `kill %2`, etc., según los números de trabajo que muestre la terminal.

### Comprobación de la ejecución

El Gateway expone `http://localhost:8080/actuator/health`. Una respuesta `UP` indica que el Gateway está activo; las peticiones a sus alias permiten comprobar también los microservicios de destino.

El frontend se ejecuta desde su propio repositorio con `npm ci` (primera instalación) y `npm run dev -- --port 5173 --strictPort`. La dirección de la API es `http://localhost:8080/api/v1`.

Repositorio frontend: [FrontEnd_ViajeSeguro](https://github.com/AmoQueso48/FrontEnd_ViajeSeguro).

## Gateway y máscaras de API REST

Definimos diez alias mediante `Path` y `RewritePath` en `Gateway/src/main/resources/application.yml`. El frontend consume estas rutas públicas sin utilizar las rutas internas de cada servicio.

| Alias público | Ruta interna | Servicio |
| --- | --- | --- |
| `/api/v1/acceso` | `/interno/identidad/auth` | Identidad |
| `/api/v1/personas` | `/interno/identidad/usuarios` | Identidad |
| `/api/v1/unidades` | `/interno/flota/vehiculos` | Flota |
| `/api/v1/abastecimiento` | `/interno/flota/combustible` | Flota |
| `/api/v1/revisiones` | `/interno/flota/mantenimiento` | Flota |
| `/api/v1/reservas` | `/interno/operaciones/viajes` | Operaciones |
| `/api/v1/alertas` | `/interno/operaciones/novedades` | Operaciones |
| `/api/v1/analitica` | `/interno/reportes` | Reportes |
| `/api/v1/tarifario` | `/interno/catalogo/tipos-servicio` | Catálogo |
| `/api/v1/servicios` | `/interno/catalogo/tipos-servicio` | Catálogo |

Los sufijos de las rutas (por ejemplo `/{id}`) se mantienen al realizar la traducción. Los dos alias de Catálogo apuntan al mismo controlador. Esta configuración no depende del antiguo backend monolítico.

## Funcionalidades y reglas de negocio

- Usuarios: registro de clientes, inicio de sesión, renovación de tokens y administración de cuentas por rol.
- Flota: CRUD de vehículos, registros de combustible y mantenimientos; alertas de kilometraje y disponibilidad.
- Catálogo: CRUD de tipos de transporte, códigos, precios base, precios por kilómetro y estado activo.
- Operaciones: solicitudes de viaje, asignación de vehículos y conductores, cambios de estado, incidencias, cancelaciones y calificaciones.
- Reportes: indicadores acumulados de uso de flota, viajes por estado, pasajeros, calificaciones, combustible, mantenimiento e incidencias.

Para crear o editar una solicitud se requiere un tipo de servicio activo y una distancia estimada de al menos 0,1 km. En `ViajeService` utilizamos la consulta `calcularCosto` de `ViajeRepository` para obtener el precio vigente desde `tipos_servicio`:

```text
costoTotal = precioBase + precioPorKm * kmEstimados
```

Guardamos la distancia y el costo total del viaje en MySQL. Por ejemplo, con un precio base de $15.000 y $500 por km, un recorrido de 120 km tiene un costo estimado de $75.000. Los reportes actuales no agregan los costos de los viajes como ingresos de facturación.

## Base de datos

Las tablas principales son `usuarios`, `vehiculos`, `viajes`, `novedades`, `registros_combustible`, `mantenimientos` y `tipos_servicio`.

Al iniciar una base nueva, Identidad, Flota y Catálogo pueden registrar datos iniciales de demostración. Las cuentas iniciales de Identidad son `admin@gmail.com`, `mosquito@gmail.com`, `conductor@gmail.com` y `conductor2@gmail.com`. Su contraseña se establece mediante `DEMO_PASSWORD` cuando se crean las cuentas; cambiar esta variable no modifica usuarios ya existentes.

## Autenticación y permisos

El registro público crea cuentas CLIENTE. Identidad comprueba las contraseñas con BCrypt y emite tokens JWT firmados. Las peticiones protegidas incluyen el encabezado `Authorization: Bearer <token>`. Cada microservicio valida el token y aplica las restricciones correspondientes.

| Rol | Acciones principales |
| --- | --- |
| ADMIN | Mantenedores, asignación y administración de viajes, resolución de incidencias y reportes. |
| CLIENTE | Consultar servicios y sus propios viajes, solicitar, cancelar y calificar viajes según su estado. |
| CONDUCTOR | Consultar servicios y órdenes propias, actualizar estados autorizados y registrar incidencias. |

La ausencia de autenticación válida devuelve 401 y la falta de permisos devuelve 403. Las máscaras del Gateway organizan el acceso, pero no sustituyen la autorización en el backend.

## Swagger y pruebas con Postman

| Servicio | Swagger |
| --- | --- |
| Identidad | http://localhost:8081/swagger-ui/index.html |
| Flota | http://localhost:8082/swagger-ui/index.html |
| Operaciones | http://localhost:8083/swagger-ui/index.html |
| Reportes | http://localhost:8084/swagger-ui/index.html |
| Catálogo | http://localhost:8085/swagger-ui/index.html |

Para comprobar el acceso mediante el Gateway utilizamos `POST http://localhost:8080/api/v1/acceso/login` con el correo, contraseña y rol de una cuenta de demostración. Con el token recibido podemos consultar, por ejemplo, `GET http://localhost:8080/api/v1/unidades` como administrador.

Para el CRUD de vehículos utilizamos GET y POST en `/api/v1/unidades` y GET, PUT y DELETE en `/api/v1/unidades/{id}`. Los códigos esperados de las operaciones exitosas son 200, 201 o 204, según corresponda.

Ejemplo de una solicitud de viaje (POST `/api/v1/reservas`, con token de cliente y una fecha futura):

```json
{
  "origen": "Santiago",
  "destino": "Valparaiso",
  "cantidadPasajeros": 4,
  "tipoServicio": "SR002",
  "fechaHora": "2027-01-20T10:00:00",
  "kmEstimados": 120
}
```

La fecha debe adaptarse al día de la prueba. La documentación detallada de los endpoints, permisos y respuestas se encuentra en los anexos del proyecto.

## Testing

El código contiene 13 pruebas automatizadas de Identidad y 2 del Gateway. Las primeras comprueban autenticación, seguridad y CRUD con MockMvc y una base H2 en memoria. Las pruebas del Gateway verifican sus diez máscaras y la ausencia de la ruta de respaldo al monolito.

Desde la raíz, en PowerShell:

```powershell
Push-Location Identidad
.\mvnw.cmd test
Pop-Location
Push-Location Gateway
.\mvnw.cmd test
Pop-Location
```

En macOS o Linux:

```bash
(cd Identidad && sh ./mvnw test)
(cd Gateway && sh ./mvnw test)
```

Complementamos estas pruebas con comprobaciones funcionales mediante Swagger, Postman, MySQL y el frontend. No todos los microservicios cuentan con pruebas automatizadas propias.

## Alcance de la entrega

La versión final se ejecuta localmente y utiliza una base de datos compartida. El Gateway centraliza el enrutamiento y cada microservicio tiene su propia aplicación. Para una implementación productiva sería necesario reforzar la configuración de red, HTTPS, las credenciales, el aislamiento de los datos y la cobertura de pruebas.
