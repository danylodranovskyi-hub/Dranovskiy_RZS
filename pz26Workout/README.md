# ПЗ 2.6 — MongoDB + PostgreSQL polyglot persistence

Окремий проєкт **`pz26Workout`**. Основна сутність **`Workout`** лишається в **PostgreSQL**; до неї додано доречні документи **`WorkoutComment`** у **MongoDB**. Лише backend.

## Що реалізовано

- **MongoDB у Docker**: `mongo:7`, сервіс `mongodb`, порт `27017`, volume `workout_mongo_data`.
- **PostgreSQL у Docker**: `postgres:16-alpine`, Liquibase, `ddl-auto: validate`, порт `5432`.
- Залежність `org.springframework.boot:spring-boot-starter-data-mongodb`.
- Тестові залежності `spring-boot-starter-data-mongodb-test`, `org.testcontainers:testcontainers-mongodb`, `org.testcontainers:testcontainers-junit-jupiter`, `org.testcontainers:testcontainers-postgresql`, `spring-boot-testcontainers`.
- `@Document(collection = "workout_comments")`, `@Id String id`, `Long workoutId`, `author`, `text`, `Instant createdAt`.
- `@Indexed workoutId`; `_id` документа мапиться на поле `id`; `workoutId` — звичайне поле, **не** foreign key.
- `MongoRepository<WorkoutComment, String>` з повним CRUD.
- Похідний метод:
  ```java
  List<WorkoutComment> findByWorkoutIdOrderByCreatedAtDesc(Long workoutId);
  ```
- `WorkoutCommentRequest`, `WorkoutCommentDto`, `@Valid`, `@NotBlank`, `@Size`.
- `WorkoutCommentService`, `WorkoutCommentController`.
- `WorkoutNotFoundException`, `WorkoutCommentNotFoundException`, `GlobalExceptionHandler`.
- З **PZ 2.3** збережено PostgreSQL CRUD, `@Entity`, `@Table`, `@GeneratedValue(IDENTITY)`, `JpaRepository`, `JpaWorkoutRepositoryAdapter`, `InMemoryWorkoutRepository`, `@Primary`, `@Profile`, `Pageable`, `Page`, `PageDto`, `/page`, `findByCategoryContainingIgnoreCase`, `sort`, `category`, `@Query`, `workout_speed_view`, `count_workouts_by_category`.
- `requests.md`, Docker Compose, Maven Wrapper.

## Чому саме цей документ у MongoDB, а основна сутність — у PostgreSQL

**Polyglot persistence** означає, що різні дані використовують різні сховища залежно від потреб. Це не означає переносити все в MongoDB.

**`Workout` у PostgreSQL, бо:**

- основний каталог має сталу структуру;
- потрібні SQL-запити, фільтри, сортування, пагінація `Page`, Liquibase-схема;
- потрібна `ddl-auto=validate`, relational integrity для самого `Workout`;
- `workoutId` у коментарі не може бути PostgreSQL foreign key на таблицю `workouts`, бо сам `WorkoutComment` живе в MongoDB.

**`WorkoutComment` у MongoDB, бо:**

- це доречна документна колекція для коментарів/відгуків/нотаток/логів;
- кожен документ має незалежну, гнучку структуру, може еволюціонувати без міграції колонок;
- природно зберігаються вкладені масиви/поля (наприклад `replies`, `tags`, `metadata`), не потребують окремої таблиці та `JOIN`;
- може масштабуватися незалежно від PostgreSQL;
- пошук за `workoutId`, `createdAt`, `author` простий у Mongo.

## Архітектура

```text
PostgreSQL: workouts (@Entity Workout, Liquibase)
   ↑ exists check: workoutRepository.findById(workoutId).isEmpty() ? 404
   │
web WorkoutCommentController
   ↓
WorkoutCommentService
   ↓
MongoDB: workout_comments (@Document WorkoutComment)
   ↓
WorkoutCommentRepository extends MongoRepository<WorkoutComment, String>
```

```text
web → service → repository → domain
```

DIP збережено: сервіси залежать від інтерфейсів `WorkoutRepository`, `WorkoutCommentRepository`, `WorkoutMapper`; PostgreSQL-реалізація може бути `JpaWorkoutRepositoryAdapter`, `InMemoryWorkoutRepository`, Mongo-реалізацію генерує Spring Data.

## Сутність `WorkoutComment`

```java
@Document(collection = "workout_comments")
public class WorkoutComment {
    @Id private String id;
    @Indexed private Long workoutId;
    private String author;
    private String text;
    private Instant createdAt;
}
```

- `id` — Mongo `_id`, рядок; генерується MongoDB / драйвером.
- `workoutId` — id `Workout` в PostgreSQL, тип `Long`; не `@ManyToOne`, не `@ForeignKey`, не JPA `@Id`.
- `author` — хто залишив коментар.
- `text` — вільний текст; `@Size(max = 1000)`, `@NotBlank`.
- `createdAt` — `Instant`, server-side `Instant.now()`, для сортування `OrderByCreatedAtDesc`.

## REST API

### Основна PostgreSQL-сутність

```http
GET    /api/workouts
GET    /api/workouts/{id}
POST   /api/workouts
PUT    /api/workouts/{id}
DELETE /api/workouts/{id}
GET    /api/workouts/page?page=0&size=5&sort=title,asc
GET    /api/workouts/page?page=1&size=5&sort=title,asc
GET    /api/workouts/page?page=0&size=5&sort=durationMinutes,desc&category=Cardio
```

### Документи `WorkoutComment`

```http
GET    /api/workouts/{workoutId}/comments
GET    /api/workouts/{workoutId}/comments/{commentId}
POST   /api/workouts/{workoutId}/comments
PUT    /api/workouts/{workoutId}/comments/{commentId}
DELETE /api/workouts/{workoutId}/comments/{commentId}
```

`POST`:

```json
{
  "author": "Danila",
  "text": "Flexible note in MongoDB"
}
```

`POST` → `201 Created`; `GET` перелік — `List<WorkoutCommentDto>`, найновіші першими; `PUT` → `200`; `DELETE` → `204`. `WorkoutCommentDto` назовні, не доменний документ.

**Перевірка узгодженості:**

```java
if (workoutRepository.findById(workoutId).isEmpty()) {
    throw new WorkoutNotFoundException(workoutId);   // → 404
}
commentRepository.save(comment);
```

Перед `create`, `find`, `update`, `delete`, `findByWorkoutId` перевіряється, що `Workout` існує в PostgreSQL. `findComment(commentId)` перевіряє `commentId`. `ensureCommentBelongsToWorkout` перевіряє `comment.workoutId == workoutId`. Якщо основного запису немає — `404`, коментар **не** зберігається. Порожній `author`/`text`, зайві поля/некоректний JSON, порушення `@Size` — `400`.

## `@Valid` і обробка помилок

```java
@Valid @RequestBody WorkoutCommentRequest request
```

`WorkoutCommentRequest`:

```java
@NotBlank @Size(max = 120) String author,
@NotBlank @Size(max = 1000) String text
```

`GlobalExceptionHandler` `@RestControllerAdvice`, `@ExceptionHandler`, `ErrorResponse(status,error,message,details)`. Обробляються `WorkoutNotFoundException`, `WorkoutCommentNotFoundException`, `MethodArgumentNotValidException`, `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `HttpRequestMethodNotSupportedException`, `HttpMediaTypeNotSupportedException`, `NoResourceFoundException`, fallback `Exception`. `@Size` + `@NotBlank` повертають `400`, `@Validation`. `404` у Mongo-документі й 404 у PostgreSQL-основній сутності мають різні `WorkoutNotFoundException` / `WorkoutCommentNotFoundException`.

## Consistency: що гарантує застосунок, а що ні

- **Між Postgres і Mongo немає зовнішнього ключа.** `workoutId` не може бути `FK`, і PostgreSQL не бачить Mongo-документи.
- Перед додаванням документа `WorkoutCommentService` перевіряє `Workout` у PostgreSQL.
- Немає розподіленої транзакції між PostgreSQL + MongoDB. `@Transactional` для PostgreSQL не відкочує Mongo; `@Transactional(MongoDB...)` не відкочує PostgreSQL. Потрібні двофазний commit/transactions, compensating action, outbox, retry, reconciliation, якщо вимагається atomicity.
- `POST` може перевірити `Workout`, але між перевіркою `findById` і `save` основний запис може бути видалено; поточний проєкт не блокує цей race.
- При `DELETE Workout` у PostgreSQL документи Mongo автоматично не видаляються. Якщо потрібно, додати `findByWorkoutId` + `delete`, `@PreRemove`, `deleteByWorkoutId`, outbox/compensation або periodic orphan cleanup. У цій роботі перевірка перед додаванням — `findById`, повний cascade між сховищами не реалізований.
- Узгодженість забезпечує застосунок, не БД.

## Liquibase / PostgreSQL

`spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.yaml`. `spring.jpa.hibernate.ddl-auto=validate`. `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`. `spring.data.mongodb.uri`, наприклад `mongodb://localhost:27017/workoutdb`.

На чистій базі Liquibase створює `workouts`, `search_vector` у розширеній версії, VIEW/function тощо, `002` seed. MongoDB не потребує Liquibase-схеми для `workout_comments`; гнучкі поля можна додавати без `ALTER TABLE`. `search_vector` / `tsvector` / `GIN` / `ts_rank` — для PostgreSQL 2.5, не для Mongo.

## Testcontainers

**`WorkoutCommentRepositoryTest`** — `@DataMongoTest` + `@Testcontainers`, real `MongoDBContainer("mongo:7")`, `@Container @ServiceConnection`, `@BeforeEach repository.deleteAll()`, `@TestMethodOrder(MethodOrderer.Random.class)`. `@DataMongoTest` піднімає лише Mongo/repository-слайс, не всі PostgreSQL/web біни, і не використовує embedded replacement. `@ServiceConnection` підставляє `spring.data.mongodb.uri`. Автономні тести: кожен сам створює дані, перевіряє лише свої, не покладається на `id`, `createdAt`, seed, порядок інших тестів. Тести: full CRUD, derived query `findByWorkoutIdOrderByCreatedAtDesc`, `workoutId`, `@Id`, `_id`, `createdAt`, ordering `new`, `old`, no leakage from `workoutId=2`.

**`WorkoutCommentServiceTest`** — Mockito; перевіряє check `Workout`, `WorkoutNotFoundException`, `@Id` output, `workoutId`, `author`, `text`, `createdAt`, `save`, derived query, `@Valid` boundaries у controller test.

**`WorkoutCommentControllerTest`** — `@WebMvcTest(WorkoutCommentController.class)` + `@MockitoBean`, `MockMvc`, list/create/update/delete, `@Valid`, `400`, `404`, `201`, `204`.

**`WorkoutCommentPolyglotIntegrationTest`** — `@SpringBootTest` + `@AutoConfigureMockMvc`, **PostgreSQL Testcontainers + MongoDB Testcontainers**, `@ServiceConnection`, `@DynamicPropertySource` з базового PostgreSQL-класу; `@BeforeEach` чистить `workouts`, `workout_comments`. Повний шлях: `POST 404`, `POST`, `GET`, `PUT`, `GET id`, `DELETE`, `GET list`, перевірка `Workout` у Postgres і Mongo стан; comment видаляється з Mongo, `Workout` лишається в Postgres.

**`AbstractPostgresIntegrationTest`** — shared `postgres:16-alpine`, `@DynamicPropertySource`. Інші `@SpringBootTest` PostgreSQL-тести з 2.3.

Поточний стан: **53 тести, 0 failures, 0 errors**, `BUILD SUCCESS`. Потрібен **Docker**; **JDK 21**; `postgres:16-alpine`, `mongo:7`.

```powershell
$env:JAVA_HOME='C:\Users\Maximka\.jdks\openjdk-21.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean test
```

Точково:

```powershell
.\mvnw.cmd -Dtest=WorkoutCommentRepositoryTest test
.\mvnw.cmd -Dtest=WorkoutCommentServiceTest test
.\mvnw.cmd -Dtest=WorkoutCommentControllerTest test
.\mvnw.cmd -Dtest=WorkoutCommentPolyglotIntegrationTest test
.\mvnw.cmd -Dtest=WorkoutPaginationIntegrationTest test
```

Rancher Desktop: `TESTCONTAINERS_RYUK_DISABLED=true`; Ryuk in surefire:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-surefire-plugin</artifactId>
  <configuration>
    <environmentVariables>
      <TESTCONTAINERS_RYUK_DISABLED>true</TESTCONTAINERS_RYUK_DISABLED>
    </environmentVariables>
  </configuration>
</plugin>
```

Без Ryuk завислі контейнери можна прибрати `docker ps` + `docker rm -f`. `postgres:16-alpine` використовується замість Debian `postgres:16`, щоб не зламатися на `Europe/Kiev`.

## Запуск

```powershell
cd C:\Aiproject\pz26Workout
docker compose up -d          # PostgreSQL + MongoDB
$env:JAVA_HOME='C:\Users\Maximka\.jdks\openjdk-21.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

```http
GET http://localhost:8080/api/workouts
GET http://localhost:8080/api/workouts/1/comments
POST http://localhost:8080/api/workouts/1/comments
PUT http://localhost:8080/api/workouts/1/comments/<comment-id>
DELETE http://localhost:8080/api/workouts/1/comments/<comment-id>
```

Детальні приклади та помилки — у [`requests.md`](requests.md).

### Port 8080 busy

```powershell
Get-NetTCPConnection -LocalPort 8080 | Select-Object -ExpandProperty OwningProcess | ForEach-Object { Stop-Process -Id $_ -Force }
```

або інший порт:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### IntelliJ

Project SDK `openjdk-21`, language 21, Bundled Maven 3.9.16, `Maven -> Reload All Maven Projects`, `Invalidate Caches / Restart`, видалити `.idea`, `.iml`, `target`, `out`, кеші; `JAVA_HOME=C:\Users\Maximka\.jdks\openjdk-21.0.2`; не `openjdk-26`; відкрити `C:\Aiproject\pz26Workout`, не `C:\Aiproject`. `No implementation for ArtifactHandlerManager` → Bundled Maven 3.9.16, не project wrapper Maven 3.10.2.

## Класи

### `com.example.pz26workout`

- **`Pz26WorkoutApplication`** — `@SpringBootApplication`, `SpringApplication.run`, точка входу.

### `domain`

- **`Workout`** — JPA `@Entity`, `@Table("workouts")`, PostgreSQL-поля `id`, `title`, `category`, `durationMinutes`, `distanceKm`, `notes`, `@GeneratedValue(IDENTITY)`, getters/setters.
- **`WorkoutComment`** — Mongo `@Document`, `@Id`, `workoutId`, `author`, `text`, `createdAt`, no-arg/full constructors, getters/setters.
- `workoutId` — link, not DB FK.

### `repository`

- **`WorkoutRepository`** — доменний repository contract `findAll`, `findAll(Pageable)`, `findByCategoryContainingIgnoreCase`, `findById`, `save`, `deleteById`, `searchFullText` у розширеній 2.5-базі (у чистому 2.3 без `searchFullText`).
- **`WorkoutJpaRepository extends JpaRepository<Workout, Long>`** — Spring Data repository for PostgreSQL `Workout`, `findByCategoryContainingIgnoreCase`.
- **`JpaWorkoutRepositoryAdapter`** — `@Primary`, `@Profile("!inmemory")`, `@Repository`, делегує `WorkoutJpaRepository`.
- **`InMemoryWorkoutRepository`** — `@Profile("inmemory")`, `ConcurrentHashMap`, `AtomicLong`, paging/sorting, старий repository.
- **`WorkoutCommentRepository extends MongoRepository<WorkoutComment, String>`** — CRUD + `findByWorkoutIdOrderByCreatedAtDesc`.
- **`WorkoutAnalyticsRepository`** — native `@Query`, `workout_speed_view`, `count_workouts_by_category`, `@Param`.

### `service`

- **`WorkoutService`** — PostgreSQL `Workout` CRUD + `getAll`, `getPage`, `getById`, `create`, `update`, `delete`, filter, mapper, `PageDto`, `WorkoutNotFoundException`.
- **`WorkoutCommentService`** — `findByWorkoutId`, `findById`, `create`, `update`, `delete`, `ensureWorkoutExists`, `findComment`, `ensureCommentBelongsToWorkout`, `toDto`, check `Workout` in Postgres, `workoutId`, `createdAt`, `WorkoutCommentDto`, `WorkoutCommentRequest`, no cross-store atomicity.
- **`WorkoutAnalyticsService`** — `getSpeedView`, `countByCategory`, `WorkoutSpeedDto`, `CategoryCountDto`, `@Profile("!inmemory")`.

### `web`

- **`WorkoutController`** — `@RestController`, `/api/workouts`, GET list, `/page`, `/{id}`, POST 201, PUT, DELETE 204, `@Valid`, `@PageableDefault`, `@RequestParam`, `PageDto`.
- **`WorkoutCommentController`** — `/api/workouts/{workoutId}/comments`, list, read, create 201, update, delete 204, `@Valid`, `@PathVariable`, `@RequestBody`, `@ResponseStatus`.
- **`WorkoutAnalyticsController`** — `/api/workouts/analytics/speed`, `/api/workouts/analytics/count`.
- **`GlobalExceptionHandler`** — `@RestControllerAdvice`, `@ExceptionHandler`, `ErrorResponse`, `HttpStatus`, log, `List`, unified errors.
- **`ErrorResponse`** — `status`, `error`, `message`, `details`.

### `web.dto`

- **`WorkoutCardDto`** — `id`, `title`, `category`, `durationMinutes`.
- **`WorkoutDetailDto`** — full `Workout`.
- **`WorkoutRequest`** — create/update `Workout`, Jakarta Validation.
- **`WorkoutCommentRequest`** — `author`, `text`, `@NotBlank`, `@Size`.
- **`WorkoutCommentDto`** — `id`, `workoutId`, `author`, `text`, `createdAt`.
- **`PageDto`** — `content`, `page`, `size`, `totalElements`, `totalPages`, `PageDto.from`.
- **`WorkoutSpeedDto`, `CategoryCountDto`.**

### `mapper`

- **`WorkoutMapper`** — `toCardDto`, `toDetailDto`, `toEntity`, `applyRequest`; **`WorkoutCommentService`** uses its own `toDto`.
- No `WorkoutComment` exposure.

### `exception`

- **`WorkoutNotFoundException`** — `workoutId`, 404.
- **`WorkoutCommentNotFoundException`** — `commentId`, 404.

### `config`

- **`WorkoutSeeder`** — у **2.3** `ApplicationRunner` 4 records; у current pz26 Liquibase `002-seed-workouts` дає 20 records, `WorkoutSeeder` може лишатися в copied base лише якщо реально присутній. Поточний `pz26Workout` базується на pz23Workout; `WorkoutSeeder` у pz23 видалено на користь Liquibase.

### `src/main/resources`

- `application.yml` — `spring`, `datasource`, `jpa`, `liquibase`, `data.web.pageable`, `data.mongodb`, `logging`.
- `db/changelog/db.changelog-master.yaml`, `001-create-workouts`, `002-seed-workouts`, `003-create-workout-view`, `004-create-count-function`.
- `docker-compose.yml` — Postgres + Mongo.

### `src/test`

- `Pz26WorkoutApplicationTests`.
- `AbstractPostgresIntegrationTest`.
- `WorkoutRepositoryDataJpaTest` — якщо реально присутній у розширеній базі; current pz26 copy uses `WorkoutPaginationIntegrationTest`.
- `WorkoutPaginationIntegrationTest`, `WorkoutControllerTest`, `WorkoutServiceTest`, `WorkoutMapperTest`, `InMemoryWorkoutRepositoryTest`.
- `WorkoutCommentRepositoryTest`.
- `WorkoutCommentServiceTest`.
- `WorkoutCommentControllerTest`.
- `WorkoutCommentPolyglotIntegrationTest`.
- `WorkoutCommentReplies...`, `@Query Mongo` self-study not claimed as implemented.

## Self-study notes

- **Вкладені документи**: можна додати `List<WorkoutCommentReply> replies` усередині `WorkoutComment`, `@Field`, `@CompoundIndex`, без окремої SQL-таблиці й `JOIN`. В current code не claim as implemented.
- **Запит за вкладеним полем**: `List<WorkoutComment> findByRepliesAuthorContainingIgnoreCase(String author);`, `findByReplies_Author...`, або `@Query("{ 'replies.author': ?0 }")`, PostgreSQL-сутність не змінюється.
- **`@Document`, `@Id`, `@Field`, `@Indexed`, `@CompoundIndex`, `@CreatedDate`, `@LastModifiedDate`, `@Version`, `@Transient`, `@TextScore`, `@Query`, `Sort`, `Pageable`, `Page`, `MongoTemplate`, `Criteria`, `Aggregation`** — головні теми MongoDB.
- **N+1** у Mongo менш типовий, але вкладені документи зменшують потребу `JOIN`; у PostgreSQL `@EntityGraph`, `JOIN FETCH`.
- **`@DataMongoTest` + `@ServiceConnection`**, no embedded replacement, `mongo:7`, `@BeforeEach`, random order.
- **`requests.md`**: adding, list newest, 404, 400, filter, page 0/page 1.

## Run in IntelliJ

1. `docker compose up -d`
2. `mvnw.cmd clean test`
3. `mvnw.cmd spring-boot:run`
4. HTTP requests from `requests.md`
5. `docker compose down`, `docker compose down -v` для повного скидання PostgreSQL + Mongo.
