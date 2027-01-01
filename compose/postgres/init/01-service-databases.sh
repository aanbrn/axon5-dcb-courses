#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Creates a login role and a database for each service (ADR-0011). The comment on the mount of this directory in
# compose/infra.yaml says when the PostgreSQL image runs it.
#
# Passwords reach psql as variables and are interpolated as quoted literals (`:'name'`), never spliced into the SQL
# text.
set -euo pipefail

: "${QUERY_SERVICE_DB_PASSWORD:?QUERY_SERVICE_DB_PASSWORD is not set}"
: "${AUTOMATION_SERVICE_DB_PASSWORD:?AUTOMATION_SERVICE_DB_PASSWORD is not set}"

psql -v ON_ERROR_STOP=1 \
  --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
  -v query_service_password="$QUERY_SERVICE_DB_PASSWORD" \
  -v automation_service_password="$AUTOMATION_SERVICE_DB_PASSWORD" <<'SQL'
CREATE ROLE query_service LOGIN PASSWORD :'query_service_password';
CREATE DATABASE query_service OWNER query_service;
CREATE ROLE automation_service LOGIN PASSWORD :'automation_service_password';
CREATE DATABASE automation_service OWNER automation_service;
SQL
