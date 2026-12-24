#!/bin/bash
set -euo pipefail

SQLCMD="/opt/mssql-tools18/bin/sqlcmd"
HOST="${DB_HOST:-sqlserver}"
USER="${DB_USER:-sa}"
PASS="${DB_PASSWORD:?DB_PASSWORD must be set}"

echo "Esperando a SQL Server en ${HOST}..."
for i in $(seq 1 30); do
  if "$SQLCMD" -S "$HOST" -U "$USER" -P "$PASS" -C -Q "SELECT 1" >/dev/null 2>&1; then
    break
  fi
  sleep 2
done

EXISTS=$("$SQLCMD" -S "$HOST" -U "$USER" -P "$PASS" -C -h -1 -Q "SET NOCOUNT ON; SELECT COUNT(*) FROM sys.databases WHERE name = 'BDCOLEGIO'" | tr -d '[:space:]')

if [ "$EXISTS" = "0" ]; then
  echo "Inicializando esquema BDCOLEGIO..."
  "$SQLCMD" -S "$HOST" -U "$USER" -P "$PASS" -C -i /scripts/01-schema.sql
  echo "Cargando datos iniciales..."
  "$SQLCMD" -S "$HOST" -U "$USER" -P "$PASS" -C -i /scripts/02-seed.sql
  echo "Base de datos BDCOLEGIO inicializada correctamente."
else
  echo "BDCOLEGIO ya existe; se omite inicialización."
fi
