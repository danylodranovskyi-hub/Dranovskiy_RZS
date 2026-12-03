# amazonua-pz23 — Практичне заняття 2.3

Власна сутність: **Game** (PostgreSQL, Liquibase, JPA).

## Що реалізовано
- `Game` як `@Entity`, `GameJpaRepository extends JpaRepository`.
- DIP: `GameRepository` (контракт) + `JpaGameRepositoryAdapter` (`@Primary`); сервіс/контролер не залежать від JPA.
- Liquibase: `001-create-games.yaml`, `002-seed-games.yaml` (20 записів), `ddl-auto: validate`.
- Пагінація/сортування: `GET /api/games/page?page=0&size=5&sort=title,asc` → `PageDto`.
- Фільтр: `GET /api/games/page?genre=RPG` (derived query `findByGenreContainingIgnoreCase`).
- Testcontainers інтеграційний тест пагінації.

## Запуск
```bash
docker compose up -d
./mvnw spring-boot:run
./mvnw test   # JDK 21, Docker
```
