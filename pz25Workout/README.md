# ПЗ 2.5 — Workout: складні запити, пагінація і повнотекстовий пошук

Практичне заняття 2.5. Окремий проєкт на основі власної сутності **Workout** з ПЗ 2.3.
Застосунок працює на **PostgreSQL**, схема й стартові дані — через **Liquibase**, `ddl-auto: validate`.

## Стек

- Java 21
- Spring Boot 4.2.0 (у поточному проєкті; не змінює API, яке використовується нижче)
- Spring Data JPA / Hibernate
- PostgreSQL 16 Alpine, Docker
- Liquibase
- JUnit 5, AssertJ, Testcontainers

## Сутність

`Workout`:

| Поле | Тип | Опис |
|---|---|---|
| `id` | `Long` | `@Id`, `@GeneratedValue(IDENTITY)` |
| `title` | `String` | назва тренування |
| `category` | `String` | категорія: `Cardio`, `Strength`, `Mobility`, `Flexibility`, `HIIT` |
| `durationMinutes` | `int` | тривалість |
| `distanceKm` | `double` | дистанція |
| `notes` | `String` | нотатки |

Клас — `@Entity`, таблиця — `workouts`. `search_vector` **не мапться** в `Workout`; це БД-колонка `tsvector`.

## DIP та шари

```text
web -> service -> WorkoutRepository -> JpaWorkoutRepositoryAdapter -> WorkoutJpaRepository -> PostgreSQL
```

- `WorkoutRepository` — доменний контракт.
- `JpaWorkoutRepositoryAdapter` — `@Primary`, `@Profile("!inmemory")`.
- `InMemoryWorkoutRepository` — `@Profile("inmemory")`.
- `WorkoutJpaRepository extends JpaRepository<Workout, Long>`.

## База даних і Liquibase

```powershell
docker compose up -d
```

Параметри за замовчуванням:

```text
url=jdbc:postgresql://localhost:5432/workoutdb
username=workout
password=workout
```

ChangeSets:

1. `001-create-workouts.yaml` — `workouts`;
2. `002-seed-workouts.yaml` — 20 стартових записів;
3. `003-create-workout-view.yaml` — `workout_speed_view`;
4. `004-create-count-function.yaml` — `count_workouts_by_category`;
5. `005-add-workout-search-vector.yaml` — `search_vector`, GIN-індекс, тригер.

Головний файл: `src/main/resources/db/changelog/db.changelog-master.yaml`.

## Пагінація і сортування

Ендпоінт:

```http
GET /api/workouts/page?page=0&size=5&sort=title,asc
```

- `page` — номер сторінки, з `0`;
- `size` — розмір сторінки;
- `sort=поле,asc|desc`, кілька `sort` для кількох полів;
- `page` за замовчуванням `0`;
- `size` за замовчуванням `10`, `@PageableDefault(sort="title", asc)`;
- `spring.data.web.pageable.max-page-size=100`.

Spring збирає `Pageable` з параметрів запиту. Репозиторій:

```java
Page<Workout> findAll(Pageable pageable);
```

`Page<T>` виконує основний запит і додатковий **count-запит**, тому має `totalElements` і `totalPages`. `Slice<T>` легший, але не дає загальної кількості.

Назовні віддається власний `PageDto`, а не Spring `Page` цілком:

```json
{
  "content": [],
  "page": 0,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
```

`PageDto<T>` містить `content`, `page`, `size`, `totalElements`, `totalPages`. Вміст — `WorkoutCardDto`.

## Фільтр за полем

Окремий параметр `category`:

```http
GET /api/workouts/page?page=0&size=5&sort=durationMinutes,desc&category=Cardio
```

Реалізовано похідним методом Spring Data:

```java
Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable);
```

Пошук нечутливий до регістру і працює як «містить». Порожній `category` означає відсутність фільтра.

## Повнотекстовий пошук

Ендпоінт:

```http
GET /api/workouts/search?q=...
```

`GET /api/workouts/search` оголошено **перед** `/api/workouts/{id}`.

Міграція `005-add-workout-search-vector.yaml`:

- `ALTER TABLE workouts ADD COLUMN search_vector tsvector`;
- початкове заповнення `to_tsvector('simple', ...)`;
- `setweight(..., 'A')` для `title`, `'B'` для `category`, `'C'` для `notes`;
- `CREATE INDEX ... USING GIN (search_vector)`;
- `BEFORE INSERT OR UPDATE` тригер, що перераховує `NEW.search_vector`;
- `search_vector` не є полем `@Entity` і не потребує мапінгу.

Нативний запит:

```java
@Query(value = """
        SELECT * FROM workouts
        WHERE search_vector @@ plainto_tsquery('simple', :q)
        ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
        """, nativeQuery = true)
List<Workout> searchFullText(@Param("q") String q);
```

- `plainto_tsquery('simple', :q)` перетворює сирий текст на `tsquery`, нормалізує слова і ставить між ними **AND**;
- `@@` перевіряє відповідність `tsvector` до `tsquery`;
- `ts_rank` сортує за релевантністю, далі `id`;
- пошук **за словом**, а не підрядком: `morning run` не знаходить `morningstar` як `morning`;
- кілька слів звужують результат;
- `'simple'` безпечний для української, бо немає вбудованої мовної конфігурації; слова розбиваються без мовного стемінгу;
- FTS виконується нативним SQL, бо JPQL не має операторів `@@`, `tsvector`, `tsquery`, `ts_rank`.

## N+1

`spring.jpa.show-sql=true` і логер `org.hibernate.SQL` увімкнені для перевірки SQL.

**N+1**: один запит на список + N окремих запитів на ліниво завантажуваний зв'язок кожного запису. Прибрати можна `JOIN FETCH` у `@Query` або `@EntityGraph`, наприклад `@EntityGraph(attributePaths = { "author" })` для поля `author`. `attributePaths` — імена полів Java-сутності, а не колонок SQL.

Поточна `Workout` **не має** `@ManyToOne` / `@OneToMany` / `@ElementCollection`, тому немає лінивих зв'язків, які могли б породжувати N+1. Пагінація не додає зайвих запитів на зв'язки. Якщо додати зв'язок, перевіряйте SQL-логи й застосовуйте `@EntityGraph` або `JOIN FETCH`, але не для зайвих полів.

## Тести

```powershell
$env:JAVA_HOME='C:\Users\Maximka\.jdks\openjdk-21.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean test
```

Результат:

```text
Tests run: 47, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### `@DataJpaTest` + Testcontainers

`WorkoutRepositoryDataJpaTest`:

- `@DataJpaTest`;
- `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` — вимикає вбудовану БД, тестується реальний PostgreSQL;
- `@Testcontainers`, `@Container`, `@ServiceConnection`;
- `postgres:16-alpine`;
- `@DataJpaTest` транзакційний і відкочує зміни після тесту; `@BeforeEach` очищає `workouts`, у тому числі стартовий сід;
- кожен тест сам готує дані, перевіряє лише те, що створив, не покладається на `id` і не залежить від інших тестів.

Перевірено:

- 25 записів + `size=10` → 10 елементів, `totalElements=25`, `totalPages=3`;
- `page=0` / `page=1`, сортування `title,asc`;
- пошук за словом, а не підрядком;
- кілька слів звужують результат;
- порядок за `ts_rank`;
- фільтр `findByCategoryContainingIgnoreCase` з `Pageable`.

Окремо `WorkoutPaginationIntegrationTest` перевіряє `@SpringBootTest` + MockMvc + реальний PostgreSQL із Testcontainers, `/page`, `/search`-сумісність репозиторію, CRUD, VIEW і функцію.

## requests.md

У [`requests.md`](requests.md) показано:

- дві різні сторінки `page=0` / `page=1`;
- сортування `sort=...,asc|desc`;
- повнотекстовий пошук за одним словом і кількома словами;
- фільтр за `category`.

## Запуск

```powershell
docker compose up -d
$env:JAVA_HOME='C:\Users\Maximka\.jdks\openjdk-21.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Після старту Liquibase створює таблицю, 20 записів, VIEW, функцію, `search_vector`, GIN-індекс і тригер.

```powershell
curl "http://localhost:8080/api/workouts/page?page=0&size=5&sort=title,asc"
```
