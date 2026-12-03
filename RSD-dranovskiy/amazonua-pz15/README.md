# amazonua-pz15 — Практичне заняття 1.5

Власна сутність: **Game** (відеогра) — `title`, `genre`, `price`, `description`.

## Структура
- `src/main/java/.../domain` — сутність `Game`
- `dto` — `GameRequest` (валідація), `GameResponse`
- `repository` — `GameRepository` + `InMemoryGameRepository`
- `service` — `GameService`, `GameServiceImpl`, `GameMapper`
- `web` — `GameController` (CRUD, 5 ендпоінтів)
- `exception` — `GameNotFoundException`, `ErrorResponse`, `GlobalExceptionHandler`
- `src/test/...` — модульні та веб-тести

## Запуск тестів
```bash
./mvnw test
```
(під JDK 21)

## Покриті сценарії
- Service (Mockito): `findById` існуючий, `findById` неіснуючий → `GameNotFoundException`, `create` зберігає і повертає id.
- Controller (`@WebMvcTest` + `MockMvc`): GET list 200, GET/{id} 200, GET/{id} 404 з тілом, POST valid 201, POST invalid 400 з `details`, PUT 200, DELETE 204, DELETE missing 404.

## Непокриті / обмеження
- `update` not found (404) на рівні сервісу/контролера для PUT — частково покрито поведінкою сервісу, можна додати окремий тест.
- Інтеграційні тести з піднятим контекстом `@SpringBootTest` не додавались, бо достатньо `@WebMvcTest` за умовою.
