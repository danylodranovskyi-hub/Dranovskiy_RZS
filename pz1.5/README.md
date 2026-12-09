# ПЗ 1.5 — Workout: тести та глобальна обробка помилок

Продовження практичного заняття 1.3. Предметна область — тренування (`Workout`).
Проєкт містить повний CRUD із шарами `web → service → repository → domain`, DTO,
мапер, валідацію вхідних даних, глобальний обробник помилок і тести.

## Сутність

`Workout`:

| Поле | Тип | Опис |
|---|---|---|
| `id` | `Long` | ідентифікатор |
| `title` | `String` | назва тренування |
| `category` | `String` | категорія (Cardio, Strength, Mobility тощо) |
| `durationMinutes` | `int` | тривалість у хвилинах |
| `distanceKm` | `double` | дистанція в кілометрах |
| `notes` | `String` | нотатки |

Дані зберігаються в пам'яті (`InMemoryWorkoutRepository`), база даних не
використовується — це відповідає модулю «Spring Boot без бази даних».

## REST API

Базовий шлях: `/api/workouts`.

| Метод | Шлях | Успішна відповідь |
|---|---|---|
| `GET` | `/api/workouts` | `200 OK`, список карток |
| `GET` | `/api/workouts/{id}` | `200 OK`, деталі |
| `POST` | `/api/workouts` | `201 Created`, створений запис |
| `PUT` | `/api/workouts/{id}` | `200 OK`, оновлений запис |
| `DELETE` | `/api/workouts/{id}` | `204 No Content` |

Вхідне тіло для `POST`/`PUT`:

```json
{
  "title": "Morning Run",
  "category": "Cardio",
  "durationMinutes": 30,
  "distanceKm": 5.0,
  "notes": "Easy pace"
}
```

Валідація: `title` і `category` не можуть бути порожніми, `durationMinutes` має
бути більшим за нуль, `distanceKm` — нулем або більше. Невалідне тіло дає `400`.

## Єдиний формат помилки

Усі помилки повертаються у вигляді `ErrorResponse`:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Workout not found with id: 999",
  "details": []
}
```

Приклад помилки валідації:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    "category: category must not be blank",
    "distanceKm: distanceKm must be zero or greater",
    "durationMinutes: durationMinutes must be greater than zero",
    "title: title must not be blank"
  ]
}
```

`GlobalExceptionHandler` (`@RestControllerAdvice`) обробляє:

- `WorkoutNotFoundException` → `404 Not Found`;
- `MethodArgumentNotValidException` → `400 Bad Request` з переліком проблем;
- `HttpMessageNotReadableException` → `400 Bad Request` для некоректного JSON;
- `MethodArgumentTypeMismatchException` → `400 Bad Request` для некоректного `id`;
- `HttpRequestMethodNotSupportedException` → `405 Method Not Allowed`;
- `HttpMediaTypeNotSupportedException` → `415 Unsupported Media Type`;
- `NoResourceFoundException` → `404 Not Found` для невідомого шляху;
- інші винятки → `500 Internal Server Error` (без розкриття внутрішніх деталей).

## Тести

Запуск (потрібна **Java 21**):

```powershell
# Windows PowerShell
$env:JAVA_HOME = "C:\Users\Maximka\.jdks\openjdk-21.0.2"
.\mvnw.cmd test
```

```bash
# macOS / Linux
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Поточний результат: **35 тестів, 0 failures, 0 errors** (`BUILD SUCCESS`).

`@MockitoBean` — актуальна заміна `@MockBean` у Spring Boot 4.2. `@WebMvcTest`
автоматично підключає `@RestControllerAdvice`, тому `GlobalExceptionHandler`
бере участь у тестах контролера.

### Що покрито

| Сценарій | Рівень | Тест |
|---|---|---|
| `GET` список → `200`, перевірка полів через `jsonPath` | controller | `WorkoutControllerTest.getAll_returnsListOfCards` |
| `GET /{id}` існуючий → `200` з деталями | controller | `WorkoutControllerTest.getById_whenFound_returnsDetails` |
| `GET /{id}` неіснуючий → `404` + структуроване тіло | controller | `WorkoutControllerTest.getById_whenMissing_returns404WithStructuredBody` |
| `POST` валідний → `201` + перевірка тіла | controller | `WorkoutControllerTest.create_withValidBody_returns201AndCreatedResource` |
| `POST` невалідний → `400` + `details` | controller | `WorkoutControllerTest.create_withInvalidBody_returns400WithDetails` |
| `POST` некоректний JSON → `400` | controller | `WorkoutControllerTest.create_withMalformedJson_returns400WithStructuredBody` |
| `PUT` валідний → `200` | controller | `WorkoutControllerTest.update_withValidBody_returns200` |
| `PUT` неіснуючий → `404` + структуроване тіло | controller | `WorkoutControllerTest.update_whenMissing_returns404WithStructuredBody` |
| `PUT` з пропущеними полями → `400` + `details` | controller | `WorkoutControllerTest.update_withMissingFields_returns400WithDetails` |
| `DELETE` існуючий → `204` | controller | `WorkoutControllerTest.delete_whenFound_returns204` |
| `DELETE` неіснуючий → `404` + структуроване тіло | controller | `WorkoutControllerTest.delete_whenMissing_returns404WithStructuredBody` |
| Некоректний `id` у шляху → `400` | controller | `WorkoutControllerTest.getById_withNonNumericId_returns400WithStructuredBody` |
| Непідтримуваний метод → `405` | controller | `WorkoutControllerTest.unsupportedMethod_returns405WithStructuredBody` |
| Непідтримуваний `Content-Type` → `415` | controller | `WorkoutControllerTest.unsupportedMediaType_returns415WithStructuredBody` |
| Невідомий endpoint → `404` | controller | `WorkoutControllerTest.unknownEndpoint_returns404WithStructuredBody` |
| Непередбачений виняток → `500` | controller | `WorkoutControllerTest.unexpectedError_returns500WithStructuredBody` |
| `getAll` мапить усі елементи | service (Mockito) | `WorkoutServiceTest.getAll_mapsEveryEntityToCardDto` |
| `getById` існуючий → DTO | service (Mockito) | `WorkoutServiceTest.getById_whenFound_returnsDetailDto` |
| `getById` неіснуючий → виняток | service (Mockito) | `WorkoutServiceTest.getById_whenMissing_throwsNotFoundException` |
| `create` скидає `id`, зберігає, повертає DTO | service (Mockito) | `WorkoutServiceTest.create_resetsId_savesAndReturnsDetailDto` |
| `update` існуючий → застосовує зміни, зберігає | service (Mockito) | `WorkoutServiceTest.update_whenFound_appliesChanges_savesAndReturnsDetailDto` |
| `update` неіснуючий → виняток, без `save` | service (Mockito) | `WorkoutServiceTest.update_whenMissing_throwsNotFoundExceptionAndDoesNotSave` |
| `delete` успішний | service (Mockito) | `WorkoutServiceTest.delete_whenRepositoryDeletes_finishesWithoutException` |
| `delete` неіснуючий → виняток | service (Mockito) | `WorkoutServiceTest.delete_whenRepositoryDoesNotDelete_throwsNotFoundException` |
| Мапінг `toCardDto`, `toDetailDto`, `toEntity`, `applyRequest` | mapper | `WorkoutMapperTest` (4 тести) |
| `save`, `findById`, `findAll`, `deleteById` | repository | `InMemoryWorkoutRepositoryTest` (6 тестів) |
| Завантаження Spring-контексту | application | `Pz15WorkoutApplicationTests.contextLoads` |

### Що не покрито і чому

- **Реальна БД, транзакції, rollback** — у проєкті немає БД, використовується
  in-memory репозиторій.
- **Повний E2E через реальний HTTP-сервер** (`@SpringBootTest(webEnvironment = RANDOM_PORT)`
  + `TestRestTemplate`) — вимога ПЗ 1.5 обмежується `@WebMvcTest` + `MockMvc`;
  MVC-шар перевірено в ізоляції.
- **Безпека, авторизація, ролі** — не входили до API ПЗ 1.3/1.5.
- **Пагінація, фільтрація, сортування** — у CRUD-API немає таких параметрів.
- **Конкурентність і навантаження** — `ConcurrentHashMap` обрано для коректності
  базової роботи, але окремих стрес-тестів немає.
- **Реальні інфраструктурні збої для `500`** — сценарій перевірено симуляцією
  винятку в мок-сервісі; справжня відмова БД/мережі не відтворювалася.
