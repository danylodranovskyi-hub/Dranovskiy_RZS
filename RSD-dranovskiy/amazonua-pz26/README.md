# amazonua-pz26 — Практичне заняття 2.6

Polyglot persistence: **Game** у PostgreSQL, **Comment** (коментарі до гри) у MongoDB.

## Чому Comment у Mongo
Коментарі мають гнучку структуру (текст, автор, час, потенційно вкладені відповіді), не потребують JOIN з іншими таблицями, природно зберігаються як документи і легко масштабуються окремо від основного каталогу.

## Що реалізовано
- PostgreSQL + Liquibase для `games`.
- MongoDB (`mongo:7`) + `spring-boot-starter-data-mongodb`.
- `@Document Comment` з `@Id String`, `gameId` (звичайне поле, не FK).
- `CommentRepository extends MongoRepository` + derived query `findByGameIdOrderByCreatedAtDesc`.
- Ендпоінти: `GET/POST /api/games/{gameId}/comments`, `DELETE /api/comments/{commentId}`.
- Узгодженість: перед додаванням/читанням коментарів перевіряється існування гри в Postgres → 404.
- Інтеграційний тест: Testcontainers MongoDB + PostgreSQL.

## Запуск
```bash
docker compose up -d
./mvnw spring-boot:run
./mvnw test   # JDK 21, Docker
```
