#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "Starting infrastructure (PostgreSQL, MongoDB, RabbitMQ, Kafka, Kafka UI)..."
docker compose up -d

echo "Waiting for services to become healthy..."
docker compose ps

echo ""
echo "Infrastructure ready."
echo "  PostgreSQL : localhost:5433 (credit / credit / credit_manager)"
echo "  MongoDB    : localhost:27018 (credit / credit / credit_manager)"
echo "  RabbitMQ   : localhost:5673 (credit / credit) — UI http://localhost:15673"
echo "  Kafka      : localhost:9094"
echo "  Kafka UI   : http://localhost:8091"
echo ""
echo "Arrancar la API (perfil por defecto = postgres-rabbit):"
echo "  ./gradlew bootRun"
echo ""
echo "Otros perfiles de sustitución:"
echo "  SPRING_PROFILES_ACTIVE=mongo-rabbit ./gradlew bootRun      # Exp. A — Mongo"
echo "  SPRING_PROFILES_ACTIVE=postgres-kafka ./gradlew bootRun   # Exp. B — Kafka"
echo "  SPRING_PROFILES_ACTIVE=mongo-kafka ./gradlew bootRun     # combo"
echo ""
echo "Cliente demo (MockCustomerProfileAdapter acepta cualquier UUID en dev/test)."
