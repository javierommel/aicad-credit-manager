# AICAD Credit Manager — TFM

Backend de **gestión de créditos** para el Trabajo Final de Máster en Arquitectura de Software (AICAD).

> **Enfoque:** práctica primero → teoría después.  
> **Arquitectura:** Domain-Driven Design + Arquitectura Hexagonal (Ports & Adapters).  
> **Contrato API:** Contract-first con OpenAPI 3.

## Título del TFM

**"Diseño e implementación de un sistema de gestión de créditos basado en Domain-Driven Design y Arquitectura Hexagonal"**

## Stack

- Java 21, Spring Boot 3.5, Gradle
- **Persistencia:** PostgreSQL/JPA ↔ MongoDB (`credit.persistence.adapter`)
- **Mensajería:** RabbitMQ ↔ Kafka (`credit.events.publisher`)
- Flyway (PostgreSQL), JaCoCo ≥ 80 %, SonarQube local, CI GitHub Actions

## Arranque (dos pasos)

**Requisito:** Docker en marcha para la infraestructura.

```bash
# 1. Bases de datos y brokers
./scripts/dev-up.sh

# 2. API — perfil por defecto: postgres-rabbit (Postgres + RabbitMQ)
./gradlew bootRun
```

| Servicio | Puerto | Credenciales |
|----------|--------|--------------|
| API | http://localhost:8080/credit/api/v1 | — |
| PostgreSQL | 5433 | credit / credit |
| MongoDB | 27018 | credit / credit |
| RabbitMQ | 5673 | credit / credit |
| RabbitMQ UI | http://localhost:15673 | credit / credit |
| Kafka | 9094 | — |
| Kafka UI | http://localhost:8091 | — |

Para detener infra: `./scripts/dev-down.sh`

### ¿Cómo se crean las tablas/colecciones?

- **PostgreSQL:** automático vía **Flyway** al arrancar (`db/migration/V1__init_schema.sql`).
- **MongoDB:** colecciones se crean al **primer guardado** (schema-less).

Detalle: [docs/architecture/database-schema.md](docs/architecture/database-schema.md)

### Perfiles de sustitución (Experimentos A y B)

| Perfil | Persistencia | Mensajería | Cuándo |
|--------|--------------|------------|--------|
| `postgres-rabbit` | PostgreSQL/JPA | RabbitMQ | **Default** — línea base |
| `mongo-rabbit` | MongoDB | RabbitMQ | Exp. A — después |
| `postgres-kafka` | PostgreSQL/JPA | Kafka | Exp. B — después |
| `mongo-kafka` | MongoDB | Kafka | Combo |

```bash
SPRING_PROFILES_ACTIVE=mongo-rabbit ./gradlew bootRun
SPRING_PROFILES_ACTIVE=postgres-kafka ./gradlew bootRun
```

## Documentación

| Documento | Contenido |
|-----------|-----------|
| [docs/README.md](docs/README.md) | Índice de documentación |
| [docs/architecture/database-schema.md](docs/architecture/database-schema.md) | Flyway, Mongo, arranque |
| [docs/roadmap/infrastructure-swap-experiments.md](docs/roadmap/infrastructure-swap-experiments.md) | Experimentos 2.2.5 |
| [docs/adr/](docs/adr/) | Architecture Decision Records |

## Estructura

```
com.aicad.api
├── domain/           # Negocio puro
├── application/      # Casos de uso + puertos
└── infra/            # REST, JPA, Mongo, Rabbit, Kafka
```

## Calidad

```bash
./gradlew check    # tests + JaCoCo ≥ 80 %
```

## Estado

- [x] Sistema completo (adaptadores reales, perfiles swap, Docker)
- [x] Tests + JaCoCo ≥ 80 %
- [x] CI GitHub Actions
