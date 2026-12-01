# ViajeSeguro – SmartRoute | Backend

Equipo PeakPulse · Desarrollo Fullstack II · Evaluación parcial 3

Desarrollamos una API REST para gestionar solicitudes de transporte, asignación de vehículos y conductores, estados de viaje, calificaciones, novedades y administración de flota. Los registros se guardan en MySQL y los permisos se controlan según el perfil del usuario.

## Tecnologías y estructura

Java 21, Spring Boot 3.4.3, Maven Wrapper, Spring Data JPA, Hibernate, MySQL, Spring Security, JWT, BCrypt y Swagger. Los controladores reciben las peticiones HTTP; los servicios aplican las reglas de negocio; los repositorios gestionan los datos y las entidades representan las tablas. La configuración de seguridad y los DTO se encuentran en sus respectivos paquetes.

## Ejecución local

Requisitos: JDK 21, Git, MySQL Community Server y PowerShell. MySQL Workbench es opcional.

```powershell
git clone https://github.com/AmoQueso48/BackEnd_ViajeSeguro.git
cd BackEnd_ViajeSeguro
java -version
javac -version
```

Crear la base en MySQL:

```sql
CREATE DATABASE IF NOT EXISTS viajeseguro CHARACTER SET utf8mb4;
```

Configurar un usuario MySQL con permisos sobre el esquema. En PowerShell:

```powershell
$env:DB_USER="USUARIO_MYSQL"
$env:DB_PASSWORD="CONTRASEÑA_MYSQL"
$env:SPRING_PROFILES_ACTIVE="mysql"
.\mvnw.cmd spring-boot:run
```

`DB_URL` es opcional (por defecto `jdbc:mysql://localhost:3306/viajeseguro`). Hibernate crea o actualiza las tablas automáticamente.

- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/swagger-ui/index.html
- Frontend: https://github.com/AmoQueso48/FrontEnd_ViajeSeguro

Al iniciar con una base vacía se crean las cuentas de demostración locales: mosquito@gmail.com (cliente), conductor@gmail.com y conductor2@gmail.com (conductores), admin@gmail.com (administrador). La contraseña local de prueba es `123456`; no utilizarla en AWS ni en producción. El registro público solo crea clientes.

## Pruebas y compilación

En una terminal sin perfil mysql ni ec2:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
.\mvnw.cmd clean test
.\mvnw.cmd clean package
Get-ChildItem .\target\*.jar
```

La suite incluye nueve pruebas de integración con MockMvc y H2 en memoria: CRUD, autenticación, permisos, protección de contraseña, renovación JWT, fecha de viaje, cancelación y mantenimiento/combustible. Postman permite comprobar las peticiones HTTP contra la API en ejecución.

## Despliegue en AWS Academy

El perfil `ec2` permite ejecutar el mismo JAR en Amazon Linux. Utilizamos Amazon Corretto 21, MySQL Community 8.4, Nginx y una instancia t2.micro con 2 GiB de swap. El acceso se realiza de manera privada mediante SSH. Consultar [DESPLIEGUE_EC2.md](DESPLIEGUE_EC2.md) para configurar el servidor, el servicio systemd y las pruebas remotas.

## Alcance y seguridad

Las tablas son usuarios, vehiculos, viajes, novedades y registros_combustible. Se valida la propiedad de los viajes, capacidad, disponibilidad y mantenimiento vencido. Los reportes son acumulados; no hay GPS ni historial completo de mantenimientos correctivos. Las claves privadas, contraseñas, tokens y archivos de datos locales no se versionan. Para publicar en Internet se requiere HTTPS y una revisión adicional de seguridad.
