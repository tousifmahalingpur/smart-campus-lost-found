#!/bin/sh
set -e

# Update Tomcat HTTP port to match cloud host $PORT (Render/Railway/Fly.io)
PORT_VALUE="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${PORT_VALUE}\"/g" /usr/local/tomcat/conf/server.xml

# Cap JVM memory cleanly for Render Free (512 MB total container RAM)
export JAVA_OPTS="${JAVA_OPTS:--Xms64m -Xmx192m -XX:+UseSerialGC -Dfile.encoding=UTF-8}"

# If no external MySQL URL is provided, start a lightweight built-in MariaDB instance
# (MySQL-compatible) so the live demo works out-of-the-box with zero external setup.
if [ -z "${SMART_CAMPUS_DB_URL}" ]; then
    if [ "${SMART_CAMPUS_REQUIRE_EXTERNAL_DB:-false}" = "true" ]; then
        echo "[Smart Campus] ERROR: SMART_CAMPUS_DB_URL is required in this deployment to prevent data loss."
        exit 1
    fi

    echo "[Smart Campus] No SMART_CAMPUS_DB_URL set — starting embedded MariaDB..."

    mkdir -p /run/mysqld /var/lib/mysql
    chown -R mysql:mysql /run/mysqld /var/lib/mysql

    if [ ! -d /var/lib/mysql/mysql ]; then
        mariadb-install-db --user=mysql --datadir=/var/lib/mysql --skip-test-db >/dev/null 2>&1
    fi

    # Start MariaDB with low-memory tuning suitable for 512 MB free containers
    mariadbd \
        --user=mysql \
        --datadir=/var/lib/mysql \
        --socket=/run/mysqld/mysqld.sock \
        --pid-file=/run/mysqld/mysqld.pid \
        --bind-address=127.0.0.1 \
        --port=3306 \
        --innodb-buffer-pool-size=32M \
        --innodb-log-buffer-size=4M \
        --key-buffer-size=8M \
        --max-connections=25 \
        --performance-schema=OFF \
        --skip-log-bin \
        --character-set-server=utf8mb4 \
        --collation-server=utf8mb4_unicode_ci &

    # Wait up to 30s for MariaDB to accept local connections
    i=0
    until mariadb-admin --socket=/run/mysqld/mysqld.sock ping --silent >/dev/null 2>&1; do
        i=$((i + 1))
        if [ "$i" -ge 30 ]; then
            echo "[Smart Campus] ERROR: MariaDB failed to start within 30 seconds."
            exit 1
        fi
        sleep 1
    done

    # Generate a fresh local database password per container start (never hardcoded)
    LOCAL_DB_PASS="$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 24)"

    # Initialize schema from the project SQL script (idempotent CREATE IF NOT EXISTS)
    mariadb --socket=/run/mysqld/mysqld.sock -u root < /app/init/smart_campus_db.sql

    # Create local TCP app user using mysql_native_password for JDBC compatibility
    mariadb --socket=/run/mysqld/mysqld.sock -u root <<EOF
CREATE USER IF NOT EXISTS 'smartcampus'@'127.0.0.1' IDENTIFIED BY '${LOCAL_DB_PASS}';
ALTER USER 'smartcampus'@'127.0.0.1' IDENTIFIED BY '${LOCAL_DB_PASS}';
GRANT ALL PRIVILEGES ON smart_campus_db.* TO 'smartcampus'@'127.0.0.1';
CREATE USER IF NOT EXISTS 'smartcampus'@'localhost' IDENTIFIED BY '${LOCAL_DB_PASS}';
ALTER USER 'smartcampus'@'localhost' IDENTIFIED BY '${LOCAL_DB_PASS}';
GRANT ALL PRIVILEGES ON smart_campus_db.* TO 'smartcampus'@'localhost';
FLUSH PRIVILEGES;
EOF

    export SMART_CAMPUS_DB_URL="jdbc:mysql://127.0.0.1:3306/smart_campus_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8"
    export SMART_CAMPUS_DB_USER="smartcampus"
    export SMART_CAMPUS_DB_PASSWORD="${LOCAL_DB_PASS}"

    echo "[Smart Campus] Embedded MariaDB ready (smart_campus_db initialized)."
else
    echo "[Smart Campus] Using external MySQL database from SMART_CAMPUS_DB_URL."
fi

# Clean up MariaDB gracefully if container receives TERM
echo "[Smart Campus] Starting Apache Tomcat 10.1 on port ${PORT_VALUE}..."
exec catalina.sh run
