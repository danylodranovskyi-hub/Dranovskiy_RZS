# amazonua-pz25 — Практичне заняття 2.5

Власна сутність: **Game** (PostgreSQL + Liquibase + FTS).

## Що реалізовано
- Пагінація/сортування: `GET /api/games/page?page=&size=&sort=`, `PageDto`.
- Фільтр: `?genre=...` (derived query).
- Повнотекстовий пошук: `GET /api/games/search?q=...` (нативний SQL, `plainto_tsquery`, `@@`, `ts_rank`).
- Міграція FTS: `003-fts-games.yaml` — `search_vector` tsvector, GIN index, trigger.
- Тести репозиторію: `@DataJpaTest` + `@AutoConfigureTestDatabase(replace=NONE)` + Testcontainers PostgreSQL.

## Запуск
```bash
docker compose up -d
./mvnw spring-boot:run
./mvnw test   # JDK 21, Docker
```
