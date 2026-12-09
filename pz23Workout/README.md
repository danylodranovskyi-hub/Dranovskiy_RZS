# ПЗ 2.3 — Workout: CRUD на PostgreSQL, пагінація і сортування

Практичне заняття 2.3. Предметна область — **тренування** (`Workout`). Застосунок
зберігає тренування в **PostgreSQL**, схему й стартові дані створює **Liquibase**,
перелік віддається посторінково через `Pageable` / `Page<T>`, а інтеграційні тести
працюють із реальною БД через **Testcontainers**.

## Стек

- Java 21
- Spring Boot 4.2.0 (Spring MVC, Spring Data JPA, Hibernate 7.4)
- PostgreSQL 16 Alpine (Docker / Testcontainers)
- Liquibase 5.0
- Maven Wrapper
- JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers

## Сутність

`Workout` — тренування з полями:

| Поле | Тип | Опис |
|---|---|---|
| `id` | `Long` | ідентифікатор, генерується PostgreSQL (`IDENTITY`) |
| `title` | `String` | назва тренування, до 120 символів |
| `category` | `String` | категорія: `Cardio`, `Strength`, `Mobility`, `Flexibility`, `HIIT` |
| `durationMinutes` | `int` | тривалість у хвилинах |
| `distanceKm` | `double` | подолана відстань у кілометрах |
| `notes` | `String` | нотатки, до 1000 символів |

Клас позначено `@Entity` / `@Table(name = "workouts")`, ключ — `@Id` +
`@GeneratedValue(strategy = GenerationType.IDENTITY)`. Доменний контракт
(поля, гетери/сетери, конструктори) не змінювався.

## Архітектура та DIP

```
web (Controller, DTO)
        ↓
service (WorkoutService)
        ↓
repository (WorkoutRepository — контракт)
        ├── JpaWorkoutRepositoryAdapter  @Primary, @Profile("!inmemory")
        │        └── WorkoutJpaRepository extends JpaRepository<Workout, Long>
        └── InMemoryWorkoutRepository     @Profile("inmemory")
```

`WorkoutService` залежить лише від інтерфейсу `WorkoutRepository`. Щоб перейти з
пам'яті на PostgreSQL, достатньо було додати JPA-реалізацію та адаптер; сервіс і
контролер для CRUD не переписувалися. Стара in-memory реалізація залишилась під
профілем `inmemory`.

## База даних і Liquibase

`docker-compose.yml` піднімає PostgreSQL 16:

```bash
docker compose up -d
```

Параметри за замовчуванням:

- URL: `jdbc:postgresql://localhost:5432/workoutdb`
- користувач: `workout`
- пароль: `workout`

Їх можна перевизначити змінними `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

`application.yml` містить `spring.jpa.hibernate.ddl-auto: validate` — Hibernate
не створює таблиці, а лише перевіряє відповідність сутності схемі. Уся схема
керується Liquibase:

| ChangeSet | Що робить |
|---|---|
| `001-create-workouts.yaml` | створює таблицю `workouts` |
| `002-seed-workouts.yaml` | додає 20 стартових тренувань |
| `003-create-workout-view.yaml` | створює VIEW `workout_speed_view` |
| `004-create-count-function.yaml` | створює функцію `count_workouts_by_category` |

Головний файл — `src/main/resources/db/changelog/db.changelog-master.yaml`.
Стартових записів достатньо для кількох сторінок: при `size=5` виходить 4 сторінки.

## REST API

Базовий шлях: `/api/workouts`.

| Метод | Шлях | Призначення |
|---|---|---|
| `GET` | `/api/workouts` | повний перелік (сумісність із попередньою роботою) |
| `GET` | `/api/workouts/page?page=&size=&sort=&category=` | посторінковий перелік із метаданими |
| `GET` | `/api/workouts/{id}` | одне тренування |
| `POST` | `/api/workouts` | створити |
| `PUT` | `/api/workouts/{id}` | оновити |
| `DELETE` | `/api/workouts/{id}` | видалити |
| `GET` | `/api/workouts/analytics/speed` | читання VIEW `workout_speed_view` через нативний запит |
| `GET` | `/api/workouts/analytics/count?category=Cardio` | виклик збереженої функції PostgreSQL |

### Пагінація

Контролер приймає `Pageable`; Spring збирає його з параметрів `page`, `size` і
`sort`. Типові значення для `/page`: `size=10`, `sort=title,asc`
(`@PageableDefault`). Нумерація сторінок починається з `0`.

Сервіс повертає не Spring-`Page` назовні, а власний вузький DTO:

```json
{
  "content": [],
  "page": 0,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
```

`Page<T>` додатково виконує count-запит і тому знає `totalElements` /
`totalPages`. `Slice<T>` був би легшим, але не давав би загальної кількості.

### Фільтр

Для фільтра використано похідний метод Spring Data:

```java
Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable);
```

Він викликається, коли в `/page` передано непорожній параметр `category`.
Пошук нечутливий до регістру та працює як «містить».

### VIEW і збережена функція

- `workout_speed_view` повертає тренування з ненульовою дистанцією та обчислює
  середню швидкість `speedKmh` (км/год). Читається нативним `@Query` у
  `WorkoutAnalyticsRepository`.
- `count_workouts_by_category(p_category)` повертає кількість тренувань у
  категорії; викликається нативним запитом `SELECT count_workouts_by_category(:category)`.

## Тести

```bash
# Java 21
$env:JAVA_HOME = "C:\Users\Maximka\.jdks\openjdk-21.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

Результат: **41 тест, 0 помилок, 0 збоїв**.

- Юніт-тести мапера, сервісу, in-memory репозиторію та `@WebMvcTest` контролера.
- `WorkoutPaginationIntegrationTest` — `@SpringBootTest` + MockMvc + реальний
  PostgreSQL із Testcontainers.
- Спільний контейнер `postgres:16-alpine` піднімається один раз у
  `AbstractPostgresIntegrationTest`; `@DynamicPropertySource` передає його
  параметри Spring.
- Перед кожним інтеграційним тестом БД очищується (`DELETE FROM workouts`),
  кожен тест створює власні записи.
- Перевірено: 25 записів + `size=10` → 10 елементів, `totalElements=25`,
  `totalPages=3`; дві різні сторінки; сортування; фільтр; VIEW і функція.

Приклади реальних запитів і відповідей — у [`requests.md`](requests.md).

## Запуск

```bash
docker compose up -d
$env:JAVA_HOME = "C:\Users\Maximka\.jdks\openjdk-21.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Після старту застосунку Liquibase сам створить таблицю, 20 стартових записів,
VIEW і функцію. Перевірка:

```bash
curl "http://localhost:8080/api/workouts/page?page=0&size=5&sort=title,asc"
```
