#!/bin/bash
set -e
source /home/ec2-user/.viajeseguro.env
exec /usr/bin/java -Xms96m -Xmx256m -jar /home/ec2-user/viajeseguro.jar --spring.datasource.hikari.maximum-pool-size=3 --spring.datasource.hikari.minimum-idle=1 --server.tomcat.threads.max=20
