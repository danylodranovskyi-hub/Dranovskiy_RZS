# Приклади запитів — ПЗ 2.3

Перед запуском:

```bash
docker compose up -d
$env:JAVA_HOME = "C:\Users\Maximka\.jdks\openjdk-21.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Базовий URL: `http://localhost:8080`.

## Сторінка 0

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

## Сторінка 1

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

Сторінки різні: `page=0` починається з `Back Yoga 07`, а `page=1` — з
`Evening Mobility 04`.

## Фільтр за категорією + сортування за тривалістю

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

Фільтр реалізовано похідним методом
`findByCategoryContainingIgnoreCase`; пошук нечутливий до регістру.

## VIEW: швидкість тренувань

```http
GET /api/workouts/analytics/speed
```

```bash
curl "http://localhost:8080/api/workouts/analytics/speed"
```

```json
[
  {"id": 8, "title": "City Cycling 08", "category": "Cardio", "speedKmh": 20.00},
  {"id": 3, "title": "Interval Ride 03", "category": "Cardio", "speedKmh": 20.00},
  {"id": 17, "title": "Rowing Intervals 17", "category": "Cardio", "speedKmh": 10.29},
  {"id": 1, "title": "Morning Run 01", "category": "Cardio", "speedKmh": 8.91},
  {"id": 6, "title": "Sprint Session 06", "category": "HIIT", "speedKmh": 8.00},
  {"id": 14, "title": "Park Walk 14", "category": "Cardio", "speedKmh": 5.40},
  {"id": 11, "title": "Pool Swim 11", "category": "Cardio", "speedKmh": 2.00}
]
```

VIEW `workout_speed_view` обчислює `speedKmh = distance_km / duration_minutes * 60`
для записів із ненульовою дистанцією.

## Збережена функція: кількість за категорією

```http
GET /api/workouts/analytics/count?category=Cardio
```

```bash
curl "http://localhost:8080/api/workouts/analytics/count?category=Cardio"
```

```json
{
  "category": "Cardio",
  "count": 6
}
```

Функція PostgreSQL `count_workouts_by_category(p_category)` викликається
нативним запитом із `WorkoutAnalyticsRepository`.
