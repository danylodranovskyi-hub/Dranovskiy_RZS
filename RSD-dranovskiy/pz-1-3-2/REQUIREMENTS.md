# ПЗ 1/3 · Вимоги API для `POST /v1/zones`

Варіант **2**: ендпойнт `POST /v1/zones`.

## Призначення

`summary` зі сторінки `/docs`: **Create a zone (operator)**.

Схема відповіді (`Zone`): `id`, `name`, `kind`, `polygon`, `rules`, `created_at`.
Саме ці поля й створює форма (окрім службових `id` і `created_at`).

## Як виявляли

SENTINEL запущено локально (`http://localhost:8080`). Запити надсилалися через `curl`:

```bash
curl -i -X POST localhost:8080/v1/zones \
  -H 'Content-Type: application/json' \
  -d '{}'
```

Далі — по одному полю: відсутнє поле, недопустиме значення, неіснуючий
ідентифікатор (для полів з посиланнями), після чого створений запис читався
через `GET /v1/zones/{id}`.

## Таблиця виявлених вимог

| Поле | Вимога | Спосіб виявлення | Текст відповіді сервера |
|---|---|---|---|
| `name` | обов'язкове, непорожній рядок | `{}`; `name=`; `name` числом | `{"error":"validation","errors":["name is required (string)"],...}` |
| `name` | довжина не обмежується сервером | `name` з 300 символів | `201 Created`, запис створено |
| `polygon` | обов'язковий: масив ≥ 3 точок | `{"name":"Test"}` | `{"error":"validation","errors":["polygon is required: an array of at least 3 [lon,lat] points"],...}` |
| `polygon` | 2 точки не приймаються | `[[13,43],[14,43]]` | те саме: `polygon is required: an array of at least 3 [lon,lat] points` |
| `polygon` | кожна точка — рівно два числа | `a,b; c,d; e,f` (форма) | `{"error":"validation","errors":["each polygon point must be [lon, lat] numbers"],...}` |
| `polygon` | географічні межі **не** перевіряються | `[[999,999],[1000,1000],[1001,1001]]` | `201 Created` — сервер приймає координати поза межами |
| `kind` | необов'язкове; за замовчуванням `aoi` | запит без `kind` | `201 Created`, у відповіді `"kind":"aoi"` |
| `kind` | лише `aoi`, `restricted`, `lane`, `airspace` | `"kind":"bad"` | `{"error":"validation","errors":["kind must be one of aoi, restricted, lane, airspace"],...}` |
| `rules` | необов'язкове; за замовчуванням `{"alertOnEntry":true}` | запит без `rules` | `201 Created`, у відповіді `"rules":{"alertOnEntry":true}` |
| `rules[alertOnEntry]` | форма передає `on`/`off` → `true`/`false` | `rules[alertOnEntry]=off` | `201 Created`, `GET` повертає `"alertOnEntry":false` |
| будь-яке зайве поле | ігнорується, не зберігається | `id`, `created_at`, `foo` у тілі | `201 Created`; `GET` не містить цих полів, `id`/`created_at` згенеровані сервером |
| — | референтна цілісність | у `Zone` немає зовнішніх ключів | не застосовується: жодне поле не посилається на інший об'єкт |

## Формат форми

- `Content-Type: application/x-www-form-urlencoded` — браузерний формат; сервер
  приймає його нарівні з JSON (`src/formbody.js`).
- `Accept: text/html` (його надсилає браузер) → сервер відповідає
  **303 See Other** і `Location: /v1/zones/zon-XXXX`, а не JSON.
- `polygon` у формі — рядок `13.1,43.1; 13.9,43.1; 13.9,43.9`. Сервер перетворює
  його на масив пар чисел.
- `rules[alertOnEntry]` — checkbox: увімкнений надсилає `on`, вимкнений не
  надсилає нічого; сервер у другому випадку ставить `false`, якщо поле присутнє
  зі значенням `off`.

## Перевірка збереження

```bash
curl -i -X POST localhost:8080/v1/zones -H 'Accept: text/html' \
  --data-urlencode 'name=Form Zone' \
  --data-urlencode 'kind=lane' \
  --data-urlencode 'polygon=13.1,43.1; 13.9,43.1; 13.9,43.9'
# 303, Location: /v1/zones/zon-0006

curl localhost:8080/v1/zones/zon-0006
# {"data":{"id":"zon-0006","name":"Form Zone","kind":"lane",
#  "polygon":[[13.1,43.1],[13.9,43.1],[13.9,43.9]],
#  "rules":{"alertOnEntry":true},"created_at":"..."}}
```

## Авторизація

За замовчуванням `AUTH_MODE=optional`, а анонімний запит отримує роль
`operator` (`DEFAULT_ROLE`), тому форма працює без ключа. У режимі
`AUTH_MODE=required` потрібен ключ оператора; браузерна форма без JavaScript
не може додати заголовок `Authorization`, тому для такого режиму потрібен
проксі або ключ у URL (це обмеження зафіксовано в `DECISIONS.md`).
