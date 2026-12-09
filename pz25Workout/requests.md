# Приклади запитів — ПЗ 2.5

Перед запуском:

```powershell
docker compose up -d
$env:JAVA_HOME='C:\Users\Maximka\.jdks\openjdk-21.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Базовий URL: `http://localhost:8080`.

## Пагінований перелік: сторінка 0

```http
GET /api/workouts/page?page=0&size=5&sort=title,asc
```

```bash
curl "http://localhost:8080/api/workouts/page?page=0&size=5&sort=title,asc"
```

```json
{
  "content": [
    {"id": 7, "title": "Back Yoga 07", "category": "Flexibility", "durationMinutes": 40},
    {"id": 19, "title": "Breathing Practice 19", "category": "Mobility", "durationMinutes": 15},
    {"id": 8, "title": "City Cycling 08", "category": "Cardio", "durationMinutes": 60},
    {"id": 9, "title": "Core Workout 09", "category": "Strength", "durationMinutes": 35},
    {"id": 13, "title": "CrossFit Mix 13", "category": "HIIT", "durationMinutes": 40}
  ],
  "page": 0,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
```

## Пагінований перелік: сторінка 1

```http
GET /api/workouts/page?page=1&size=5&sort=title,asc
```

```bash
curl "http://localhost:8080/api/workouts/page?page=1&size=5&sort=title,asc"
```

```json
{
  "content": [
    {"id": 4, "title": "Evening Mobility 04", "category": "Mobility", "durationMinutes": 25},
    {"id": 10, "title": "Full Body Stretch 10", "category": "Flexibility", "durationMinutes": 30},
    {"id": 5, "title": "Functional Circuit 05", "category": "Strength", "durationMinutes": 55},
    {"id": 12, "title": "Heavy Lifting 12", "category": "Strength", "durationMinutes": 70},
    {"id": 3, "title": "Interval Ride 03", "category": "Cardio", "durationMinutes": 45}
  ],
  "page": 1,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
```

Сторінки різні: `page=0` починається з `Back Yoga 07`, а `page=1` — з `Evening Mobility 04`.

## Сортування

`?sort=поле,asc|desc`. Наприклад `sort=title,asc`, `sort=durationMinutes,desc`, `sort=category,asc`. Кілька `sort` можна передати кілька разів для кількох полів.

```http
GET /api/workouts/page?page=0&size=5&sort=durationMinutes,desc&sort=title,asc
```

## Повнотекстовий пошук `/search`

Ендпоінт оголошено перед `/{id}`.

### Одне слово

```http
GET /api/workouts/search?q=morning
```

```bash
curl "http://localhost:8080/api/workouts/search?q=morning"
```

```json
[
  {"id": 1, "title": "Morning Run 01", "category": "Cardio", "durationMinutes": 35},
  {"id": 20, "title": "Morning Warmup 20", "category": "Flexibility", "durationMinutes": 20}
]
```

Пошук `morning` знаходить **слово** `morning`, а не підрядок у `morningstar`. Результати відсортовані за `ts_rank` за спаданням релевантності, потім `id`.

### Кілька слів

```http
GET /api/workouts/search?q=morning%20run
```

```bash
curl "http://localhost:8080/api/workouts/search?q=morning%20run"
```

```json
[
  {"id": 1, "title": "Morning Run 01", "category": "Cardio", "durationMinutes": 35}
]
```

`plainto_tsquery('simple', :q)` ставить між словами логічне **AND**: `morning run` звужує результат до записів, що містять і `morning`, і `run`.

SQL-еквівалент:

```sql
SELECT *
FROM workouts
WHERE search_vector @@ plainto_tsquery('simple', 'morning run')
ORDER BY ts_rank(search_vector, plainto_tsquery('simple', 'morning run')) DESC, id;
```

`search_vector` підтримується тригером `workouts_search_vector_trigger`, тому він оновлюється при `INSERT`/`UPDATE`. `'simple'` не застосовує мовний стемінг, що безпечніше для української.

## Фільтр за полем

```http
GET /api/workouts/page?page=0&size=5&sort=durationMinutes,desc&category=Cardio
```

```bash
curl "http://localhost:8080/api/workouts/page?page=0&size=5&sort=durationMinutes,desc&category=Cardio"
```

```json
{
  "content": [
    {"id": 8, "title": "City Cycling 08", "category": "Cardio", "durationMinutes": 60},
    {"id": 14, "title": "Park Walk 14", "category": "Cardio", "durationMinutes": 50},
    {"id": 3, "title": "Interval Ride 03", "category": "Cardio", "durationMinutes": 45},
    {"id": 11, "title": "Pool Swim 11", "category": "Cardio", "durationMinutes": 45},
    {"id": 1, "title": "Morning Run 01", "category": "Cardio", "durationMinutes": 35}
  ],
  "page": 0,
  "size": 5,
  "totalElements": 6,
  "totalPages": 2
}
```

Фільтр реалізовано похідним методом `findByCategoryContainingIgnoreCase(category, pageable)`; пошук нечутливий до регістру. Фільтр і пагінація працюють разом, і `totalElements`/`totalPages` рахуються вже для відфільтрованого набору.
