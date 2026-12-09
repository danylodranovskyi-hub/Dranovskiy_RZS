# Приклади запитів — ПЗ 2.6 MongoDB + PostgreSQL polyglot persistence

## Запуск

```powershell
docker compose up -d
$env:JAVA_HOME='C:\Users\Maximka\.jdks\openjdk-21.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Базовий URL: `http://localhost:8080`. Основні `Workout` зберігаються в **PostgreSQL**, документи `WorkoutComment` — у **MongoDB**.

Спочатку подивіться id основного запису:

```http
GET /api/workouts
```

```powershell
curl "http://localhost:8080/api/workouts"
```

Далі приклади використовують `workoutId=1`, `commentId=<comment-id>`. `workoutId` — звичайне поле документа, **не** зовнішній ключ PostgreSQL. `_id` документа мапиться на `@Id id` і повертається як `id`.

## Створити документ

```http
POST /api/workouts/1/comments
Content-Type: application/json

{
  "author": "Danila",
  "text": "Ранкове тренування пройшло добре. Вільна структура нотатки."
}
```

```powershell
curl -X POST "http://localhost:8080/api/workouts/1/comments" `
  -H "Content-Type: application/json" `
  -d "{""author"":""Danila"",""text"":""Ранкове тренування пройшло добре.""}"
```

Відповідь `201 Created`:

```json
{
  "id": "<comment-id>",
  "workoutId": 1,
  "author": "Danila",
  "text": "Ранкове тренування пройшло добре. Вільна структура нотатки.",
  "createdAt": "2026-12-09T10:15:30.123456Z"
}
```

Перед `commentRepository.save(...)` сервіс виконує `workoutRepository.findById(workoutId).isEmpty()`. Якщо основного запису немає — документ не зберігається. `createdAt = Instant.now()`.

## Перелік документів для однієї основної сутності (найновіші спершу)

```http
GET /api/workouts/1/comments
```

```powershell
curl "http://localhost:8080/api/workouts/1/comments"
```

```json
[
  {
    "id": "<new-comment-id>",
    "workoutId": 1,
    "author": "Danila",
    "text": "Новіша нотатка",
    "createdAt": "2026-12-09T10:20:00Z"
  },
  {
    "id": "<old-comment-id>",
    "workoutId": 1,
    "author": "Reviewer",
    "text": "Старіша нотатка",
    "createdAt": "2026-12-09T10:15:00Z"
  }
]
```

Реалізація — похідний метод Spring Data MongoDB:

```java
List<WorkoutComment> findByWorkoutIdOrderByCreatedAtDesc(Long workoutId);
```

## Прочитати один документ

```http
GET /api/workouts/1/comments/<comment-id>
```

Сервіс перевіряє, що основний `Workout` існує в PostgreSQL, що `commentId` існує в MongoDB, і що `comment.workoutId == workoutId`.

## Оновити документ

```http
PUT /api/workouts/1/comments/<comment-id>
Content-Type: application/json

{
  "author": "Reviewer",
  "text": "Оновлений текст. У MongoDB немає міграції схеми для цього документа."
}
```

```powershell
curl -X PUT "http://localhost:8080/api/workouts/1/comments/<comment-id>" `
  -H "Content-Type: application/json" `
  -d "{""author"":""Reviewer"",""text"":""Оновлений текст.""}"
```

Оновлюються `author` і `text`; `id`, `workoutId`, `createdAt` залишаються. Відповідь `200 OK` містить `WorkoutCommentDto`.

## Видалити документ

```http
DELETE /api/workouts/1/comments/<comment-id>
```

```powershell
curl -X DELETE "http://localhost:8080/api/workouts/1/comments/<comment-id>"
```

Відповідь `204 No Content`. Основний `Workout` у PostgreSQL не видаляється. `MongoRepository` також дає `findAll`, `save`, `delete`, `deleteAll`, `findById`, `count` тощо; застосунок використовує `findById`, `save`, `delete`, `findByWorkoutIdOrderByCreatedAtDesc`, а наявність `Workout` у PostgreSQL перевіряє через `workoutRepository.findById`.

## `404`: основної сутності немає

```http
POST /api/workouts/999/comments
Content-Type: application/json

{
  "author": "Danila",
  "text": "Comment for missing workout"
}
```

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Workout not found with id: 999",
  "details": []
}
```

`WorkoutNotFoundException` повертає `404`. Якщо `commentId` не знайдено або коментар не належить `workoutId`, повертається `WorkoutCommentNotFoundException` → `404`. Документ не створюється, якщо `workoutRepository.findById(workoutId).isEmpty()`.

## `400`: порожній текст / некоректний ввід

```http
POST /api/workouts/1/comments
Content-Type: application/json

{
  "author": "Danila",
  "text": "   "
}
```

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    "text: text must not be blank"
  ]
}
```

`WorkoutCommentRequest` має `@NotBlank` для `author`, `@NotBlank` для `text`, `@Size(max = 120)`, `@Size(max = 1000)`, метод має `@Valid`. `GlobalExceptionHandler` `@RestControllerAdvice` обробляє `MethodArgumentNotValidException`. Некоректний JSON → `HttpMessageNotReadableException` → `400`. Порожній `text` не повинен доходити до `commentRepository.save`.

## Пагінація основного PostgreSQL-каталогу (з 2.3/2.5 збережено)

```http
GET /api/workouts/page?page=0&size=5&sort=title,asc
GET /api/workouts/page?page=1&size=5&sort=title,asc
GET /api/workouts/page?page=0&size=5&sort=durationMinutes,desc&category=Cardio
```

Mongo-документи не змінюють PostgreSQL-пагінацію. Polyglot persistence означає: `Workout`, фільтри, сортування, `PageDto`, Liquibase — PostgreSQL; гнучкі документи, вкладені структури/нотатки/відгуки — MongoDB; зв'язок `workoutId` підтримується в застосунку.
