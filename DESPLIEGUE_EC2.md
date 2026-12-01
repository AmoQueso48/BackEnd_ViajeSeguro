# Despliegue privado de ViajeSeguro en AWS EC2

## Infraestructura

Iniciar el Learner Lab y crear una instancia Amazon Linux 2023 x86_64 (t2.micro o tipo autorizado), IP pública y clave SSH del laboratorio. Permitir SSH (22) desde la IP autorizada; no abrir 3306, 8080 ni 8082 a Internet. Comprobar presupuesto y duración. Sustituir RUTA_CLAVE y DNS_EC2 en los ejemplos; el DNS puede cambiar al reiniciar la instancia.

```powershell
ssh -i "RUTA_CLAVE" ec2-user@DNS_EC2
```

## Java y MySQL

En Amazon Linux:

```bash
sudo dnf install -y java-21-amazon-corretto-devel
java -version
free -h
df -h /
```

En la instancia utilizada se configuró swap de 2 GiB. Solo en un servidor sin swapfile y con espacio disponible:

```bash
sudo dd if=/dev/zero of=/swapfile bs=1M count=2048
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
grep -q '^/swapfile ' /etc/fstab || echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

Instalación de MySQL utilizada en el laboratorio (paquetes EL9: Amazon Linux no es una combinación oficialmente soportada por ese repositorio; comprobar compatibilidad y firmas):

```bash
sudo dnf install -y https://repo.mysql.com/mysql84-community-release-el9.rpm
sudo cp /etc/yum.repos.d/mysql-community.repo /etc/yum.repos.d/mysql-community.repo.bak
sudo sed -i 's/\$releasever/9/g' /etc/yum.repos.d/mysql-community.repo
sudo dnf clean all
sudo dnf install -y --disablerepo='mysql*' --enablerepo=mysql-8.4-lts-community mysql-community-server
sudo systemctl enable --now mysqld
sudo systemctl status mysqld --no-pager
```

En una instalación nueva, consultar en privado la contraseña temporal (`sudo grep 'temporary password' /var/log/mysqld.log`), entrar con `MYSQL_HISTFILE=/dev/null mysql -u root -p` y ejecutar, sustituyendo las claves de ejemplo:

```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'CLAVE_ROOT_SEGURA';
CREATE DATABASE viajeseguro CHARACTER SET utf8mb4;
CREATE USER 'viajeseguro_app'@'127.0.0.1' IDENTIFIED BY 'CLAVE_APP_SEGURA';
GRANT ALL PRIVILEGES ON viajeseguro.* TO 'viajeseguro_app'@'127.0.0.1';
EXIT;
```

Probar `mysql -h 127.0.0.1 -u viajeseguro_app -p viajeseguro`. No importar usuarios de demostración locales: DataLoader solo crea cuentas cuando la tabla está vacía.

## Transferencia y configuración

Compilar en Windows con `.\mvnw.cmd clean package` sin perfil mysql/ec2. Desde la carpeta backend:

```powershell
scp -i "RUTA_CLAVE" ".\target\com.transporte-0.0.1-SNAPSHOT.jar" ec2-user@DNS_EC2:/home/ec2-user/viajeseguro.jar
scp -r -i "RUTA_CLAVE" ".\deploy" ec2-user@DNS_EC2:/home/ec2-user/
```

En EC2 crear `~/.viajeseguro.env` con permisos 600 (`umask 077; touch ~/.viajeseguro.env; chmod 600 ~/.viajeseguro.env; nano ~/.viajeseguro.env`). Completar los valores privados. JWT_SECRET se genera con `openssl rand -hex 32`; las cuatro claves de demo deben ser distintas y de al menos 12 caracteres. No versionar este archivo.

```bash
export SPRING_PROFILES_ACTIVE=ec2
export DB_USER=viajeseguro_app
export DB_PASSWORD='CLAVE_APP_SEGURA'
export JWT_SECRET='CLAVE_ALEATORIA_PRIVADA'
export DEMO_CLIENTE_PASSWORD='CLAVE_CLIENTE_PRIVADA'
export DEMO_CONDUCTOR_PASSWORD='CLAVE_CONDUCTOR_PRIVADA'
export DEMO_CONDUCTOR2_PASSWORD='CLAVE_CONDUCTOR2_PRIVADA'
export DEMO_ADMIN_PASSWORD='CLAVE_ADMIN_PRIVADA'
```

## Servicio systemd

Detener el proceso Java anterior si ocupa 8080. En EC2:

```bash
cp ~/deploy/iniciar-viajeseguro.sh ~/iniciar-viajeseguro.sh
chmod 700 ~/iniciar-viajeseguro.sh
sudo cp ~/deploy/viajeseguro.service /etc/systemd/system/viajeseguro.service
sudo systemctl daemon-reload
sudo systemctl enable --now viajeseguro
sudo systemctl status viajeseguro --no-pager
sudo journalctl -u viajeseguro -n 80 --no-pager
```

Verificar perfil ec2, conexión MySQL y arranque de Tomcat. El heap se limita a 256 MiB, aunque la JVM puede consumir más memoria total. Para actualizar el JAR, detener el servicio, transferir el nuevo archivo y volver a iniciarlo.

## Acceso y pruebas

Desde Windows (cerrar otros túneles si ocupan estos puertos):

```powershell
ssh -i "RUTA_CLAVE" -N -o ExitOnForwardFailure=yes -L 127.0.0.1:8081:127.0.0.1:8080 -L 127.0.0.1:8082:127.0.0.1:8082 ec2-user@DNS_EC2
```

Swagger: http://localhost:8081/swagger-ui/index.html. Postman: http://localhost:8081/api/v1. Aplicación: http://localhost:8082 (después de configurar Nginx según el README del frontend). Utilizar credenciales privadas de EC2 y nuevos tokens. Comprobar CRUD, 401 sin token y 403 con permisos insuficientes. Crear un viaje desde React y comprobar persistencia en MySQL mediante `SELECT id, origen, destino, estado FROM viajes ORDER BY id DESC;`.

La instancia y su acceso dependen del laboratorio educativo. No publicar las claves ni dejar recursos activos innecesariamente.
