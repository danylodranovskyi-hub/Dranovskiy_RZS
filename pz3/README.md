# Заняття 2 — Compose, томи та планування портів

**Прискорений курс з розгортання** · **Формат:** Практика · **Тривалість:** 2 год

[🇬🇧 View English version](./README.md)

---

## Передумови

[Заняття 1](../lesson1-docker-fundamentals/README-ua.md) — робочий `server/Dockerfile`, який збирає й запускає ваш бекенд окремо.

Жодних нових понять понад те, що ввело Заняття 1 — це заняття застосовує їх: оркеструє застосунок і базу даних разом та планує порти, якими користуватиметься вся ваша група до кінця курсу.

## Цілі навчання

- Написати `docker-compose.yml`, що запускає ваш бекенд і його базу даних як узгоджені сервіси, з іменованим томом і стартом, узгодженим через healthcheck.
- Зрозуміти, чому сервіси в одній мережі Compose звертаються один до одного за **ім'ям**, а не через `localhost`.
- Вивести власні непересічні порти за фіксованою формулою та створити `PORTS.md` — артефакт, від якого залежить кожне наступне заняття.

---

## 1. Навіщо Compose, а не дві команди `docker run`

Дві довгі команди `docker run` з узгодженими прапорцями мережі/тому — це саме те, де легко зробити одруківку і неможливо чисто версіонувати. **Docker Compose** замінює це одним декларативним файлом, що зберігається в Git, який `docker compose up -d` читає, щоб підняти весь стек у правильному порядку.

## 2. Файл Compose

```
.
├── docker-compose.yml       # <-- new file
├── .env                     # <-- new file (gitignored)
├── PORTS.md                 # <-- new file, produced later in this lesson
└── server/
    ├── pom.xml
    ├── src/
    │   └── main/
    │       ├── java/...                      # ваш наявний код застосунку
    │       └── resources/
    │           └── application.yml           # <-- редагується в цьому занятті, див. §5
    ├── Dockerfile
    └── .dockerignore
```

**Варіант з Postgres (Java):**

```yaml
# docker-compose.yml
services:
  server:
    build:
      context: ./server
      args:
        APP_VERSION: ${APP_VERSION:-dev}
    container_name: <lastname>-server
    restart: unless-stopped
    ports:
      - "${API_PORT}:${API_PORT}"
    environment:
      SERVER_PORT: ${API_PORT}
      DB_HOST: ${DB_HOST}
      DB_PORT: ${DB_PORT}
      DB_NAME: ${DB_NAME}
      DB_USERNAME: ${DB_USERNAME}
      DB_PASSWORD: ${DB_PASSWORD}
    depends_on:
      db:
        condition: service_healthy
    networks:
      - backend-net

  db:
    image: postgres:16-alpine
    container_name: <lastname>-db
    restart: unless-stopped
    command: ["-p", "${DB_PORT}"]
    environment:
      POSTGRES_DB: ${DB_NAME}
      POSTGRES_USER: ${DB_USERNAME}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - db-data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${DB_USERNAME} -d ${DB_NAME} -p ${DB_PORT}"]
      interval: 5s
      timeout: 5s
      retries: 5
    networks:
      - backend-net
    # No "ports:" — never publish the database, see §3.

networks:
  backend-net:
    driver: bridge

volumes:
  db-data:
```

**Варіант з MongoDB (Python):** та сама форма — замініть сервіс `db` на `image: mongo:7`, `command: ["--port", "${DB_PORT}"]`, `volumes: - db-data:/data/db`, і healthcheck `test: ["CMD", "mongosh", "--port", "${DB_PORT}", "--quiet", "--eval", "db.adminCommand('ping')"]`, змінні оточення `MONGO_INITDB_ROOT_USERNAME`/`MONGO_INITDB_ROOT_PASSWORD`/`MONGO_INITDB_DATABASE`.

<details>
<summary><strong>Альтернативне розташування: <code>Dockerfile</code> і <code>docker-compose.yml</code> в одній теці</strong></summary>

Якщо у вашому проєкті немає підтеки `server/` — увесь репозиторій *і є* бекендом, без розділення на моно-репо — `Dockerfile` і `docker-compose.yml` часто лежать поруч у корені репозиторію:

```
.
├── Dockerfile
├── .dockerignore
├── docker-compose.yml
├── .env
├── PORTS.md
├── pom.xml
└── src/
    └── main/
        ├── java/...
        └── resources/
            └── application.yml
```

Єдина обов'язкова зміна — це build-**контекст**: тепер він вказує на поточну теку замість підтеки `server/`:

```yaml
services:
  server:
    build:
      context: .              # was: ./server
      args:
        APP_VERSION: ${APP_VERSION:-dev}
    # ...решта сервісу без змін
```

Усередині самого `Dockerfile` міняти нічого не потрібно — `COPY pom.xml .` і `COPY src ./src` (Заняття 1, §3) уже резолвляться відносно тієї теки, яку Docker вважає build-контекстом, а саме на неї тепер і вказує `context:`. Дві речі варто перевірити при такому розташуванні:

- `.dockerignore` тепер застосовується до **всього кореня репозиторію**, а не лише до `server/` — переконайтеся, що він досі виключає `.git`, `.env`, `target/`/`build/` та теки IDE (Заняття 1, §4), адже build-контекст тепер — усе, що лежить поруч із `docker-compose.yml`.
- Будь-які шляхи bind-mount у `volumes:`, які ви додасте пізніше для локального hot-reload, у будь-якому разі відносні до розташування самого `docker-compose.yml`, тож ця зміна розташування насправді торкається лише рядка `build.context` вище.

</details>

## 3. Іменовані томи та база даних лише всередині мережі

Записуваний шар контейнера видаляється разом із контейнером — без **іменованого тому** `docker compose down`, а потім `up` дадуть вам порожню базу даних. `db-data:` вище керується Docker незалежно від життєвого циклу будь-якого окремого контейнера, тож він переживає цикли `down`/`up`. Видаляє його лише `docker compose down -v` — використовуйте це свідомо, а не за звичкою.

Зверніть увагу: у `db` **немає блоку `ports:`**. Це не недогляд — це значення за замовчуванням для всього цього курсу. `server` дістається до `db` через внутрішню мережу `backend-net` незалежно від того, чи опубліковано порт на хост, а на **спільній віртуальній машині** кожен опублікований порт — це ще одна річ, яка може конфліктувати з — або бути доступною для — товариша по команді чи зовнішнього світу. Залишайте `db` неопублікованим.

**Порт всередині контейнера проти порту, опублікованого на хост — `${DB_PORT}` відповідає на три різні питання:**

1. **На якому порту Postgres насправді слухає всередині власного контейнера?** За замовчуванням — завжди `5432`, значення самого образу, незалежно від того, що записано в `.env`. Саме рядок `command: ["-p", "${DB_PORT}"]` вище й змінює це; без нього `${DB_PORT}` був би просто рядком, який ніхто всередині контейнера `db` не читає.
2. **До якого порту підключається `server`?** До того, на якому `db` *насправді* слухає з пункту 1 — це той самий `${DB_PORT}`, що використовує JDBC URL у §5. Це чистий трафік контейнер-контейнер через `backend-net`; він ніколи не торкається мережевого стеку хоста, тож працює однаково незалежно від того, чи є в `db` блок `ports:`.
3. **До якого порту можна достукатися ззовні контейнера** — з вашого ноутбука, `psql`, GUI-клієнта? Ні до якого, доки в `db` немає блоку `ports:`, як і налаштовано вище. Якщо тимчасово потрібен такий доступ для локального дебагу, додайте:
   ```yaml
   ports:
     - "${DB_PORT}:${DB_PORT}"
   ```
   — той самий шаблон `HOST:CONTAINER`, який `server` уже використовує вище. Лівий `${DB_PORT}` прив'язується до реального мережевого інтерфейсу віртуальної машини, тож це має бути *ваше* унікальне, зміщене значення з `PORTS.md` (товариш по команді вже може займати звичайний `5432`); правий `${DB_PORT}` має відповідати тому, на чому `db` насправді слухає всередині (пункт 1) — з `command:`-перевизначенням вище обидва боки вже однакові, тож усе просто працює. Прибирайте цей блок назад, щойно закінчите: кожен опублікований порт на спільній віртуальній машині — це ще одна річ, доступна будь-кому іншому на ній.

## 4. Мережа — сервіси спілкуються за іменем

Compose створює `backend-net` і дає їй внутрішній DNS: **кожен сервіс звертається до іншого за іменем сервісу**, а не через `localhost` чи IP.

```
DB_HOST=db      # correct — resolves via Docker's internal DNS on backend-net
DB_HOST=localhost   # wrong — inside the `server` container, this means the server container itself
```

## 5. Spring Boot: підключення джерела даних до змінних оточення Docker

`docker-compose.yml` (§2) передає `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` у контейнер `server` як змінні оточення — але Spring Boot скористається ними, лише якщо `application.yml` написано так, щоб їх читати. Типовий, щойно згенерований `application.yml` зазвичай натомість містить захардкоджені локальні значення:

```yaml
# неправильно для Docker — DB_HOST=localhost означає "цей контейнер", а не сервіс db (§4)
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mydb
    username: postgres
    password: postgres
```

Замініть захардкоджені хост, порт і назву бази на плейсхолдери, прив'язані до тих самих імен змінних, що вже задає файл compose:

```yaml
# server/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:mydb}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:postgres}
```

(Для `application.properties`: та сама ідея, по одному ключу на рядок — `spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:mydb}`, `spring.datasource.username=${DB_USERNAME:postgres}`, `spring.datasource.password=${DB_PASSWORD:postgres}`.)

**Як формується URL:** JDBC URL для Postgres має вигляд `jdbc:postgresql://<host>:<port>/<database>`. Spring Boot резолвить будь-який `${VAR}` у файлі YAML/properties через свій `Environment` — який включає системні змінні оточення JVM — під час старту, без додаткового коду. Тож коли контейнер `server` запускається, у процесі вже є `DB_HOST=db`, `DB_PORT=5432` (або ваше зміщене значення — див. `command: ["-p", "${DB_PORT}"]` на `db` в §3), `DB_NAME=<lastname>_app` (задані блоком `environment:` у §2); Spring підставляє їх, і драйвер зрештою підключається до `jdbc:postgresql://db:${DB_PORT}/<lastname>_app` — `db`, розв'язаний через внутрішній DNS Docker точно так, як описано в §4, на тому порту, на якому `db` насправді слухає всередині (§3), а не `localhost`.

`:localhost`, `:5432`, `:mydb` після кожної назви змінної — це **значення за замовчуванням**: якщо змінна оточення не задана (наприклад, коли ви запускаєте застосунок напряму на ноутбуці, поза Docker, як передбачають Передумови цього курсу), Spring відкочується до них, тож той самий `application.yml` працює без змін в обох середовищах. Ніколи не хардкодьте тут `DB_PASSWORD` — він має надходити лише через оточення, як і будь-який інший секрет у цьому курсі.

*(Стекам FastAPI/Mongo цей синтаксис плейсхолдерів не потрібен — те саме дає пряме читання `os.environ["DB_HOST"]` або моделі `pydantic-settings`.)*

## 6. `.env`

```bash
# .env — never committed
WEB_PORT=8080
API_PORT=5000

DB_HOST=db
DB_PORT=5432          # 27017 for Mongo
DB_NAME=<lastname>_app
DB_USERNAME=<lastname>_user
DB_PASSWORD=change_me
```

Підніміть стек:

```bash
docker compose up -d --build
docker compose ps
```

`db` має дійти до стану `(healthy)` до того, як запуститься `server` — це поєднання `healthcheck` і `depends_on: condition: service_healthy`. Без цього `server` може запуститися й впасти до того, як база даних завершить завантаження.

## 7. Планування портів для спільної віртуальної машини

Досі все передбачало, що ви — єдина людина, яка може зайняти порт 5000. На спільній віртуальній машині 2–3 студенти кожен запускають власний бекенд і базу даних. Це заняття робить конфлікти неможливими за конструкцією: кожен студент один раз обирає **індекс студента** (`0`, `1` або `2`), і кожен порт, яким він користується, — це фіксоване зміщення від нього.

```
OFFSET = index × 10
```

| Сервіс | Формула | Студент 0 | Студент 1 | Студент 2 |
|---|---|---|---|---|
| Backend API (`API_PORT`) | `5000 + OFFSET` | 5000 | 5010 | 5020 |
| База даних (лише внутрішньо — ніколи не публікується) | `5432 + OFFSET` (Postgres) / `27017 + OFFSET` (Mongo) | 5432 / 27017 | 5442 / 27027 | 5452 / 27037 |
| Nginx / публічний веб-порт (Заняття 4) | `8080 + OFFSET` | 8080 | 8090 | 8100 |

**Зарезервовано, ніколи не виділяти:** `22` (SSH на віртуальну машину), `80`/`443` (лише якщо група пізніше вирішить використати один спільний Nginx на рівні всієї віртуальної машини — для цього курсу не обов'язково).

Погодьте індекси **як група, до того як торкатися віртуальної машини** — алфавіт за прізвищем цілком годиться як спосіб визначитися; сам вибір не важливий, важливо лише, щоб у кожного був окремий індекс і всі про це знали. Тоді створіть `PORTS.md` у корені репозиторію кожного учасника:

```markdown
# PORTS.md — <group> Port Map

Shared VM: <vm-ip>
Formula: OFFSET = index × 10

| Student   | Index | API  | DB (internal)        | Nginx (public) |
|-----------|-------|------|-----------------------|-----------------|
| ustynov   | 0     | 5000 | 5432 / 27017          | 8080            |
| kovalenko | 1     | 5010 | 5442 / 27027          | 8090            |
| shevchenko| 2     | 5020 | 5452 / 27037          | 8100            |

Reserved: 22 (SSH).
Last verified: <date>, by <student>, via `docker ps` + `ss -tulpn` (Lesson 3).
```

Закомітьте його. Конфігурація Nginx на Занятті 4 і публічний доступ на Занятті 5 читають напряму з цього файлу.

Оновіть локальний `.env`, щоб використовувати ваші виведені порти — ви повторно використаєте цю саму форму `.env` без змін, коли підключитеся по SSH до віртуальної машини на Занятті 3.

---

## Усунення несправностей

| Проблема | Рішення |
|---|---|
| `server` завершується, у логах — відмова в підключенні до БД | Перевірте, що `DB_HOST` — це ім'я сервісу (`db`), а не `localhost`; підтвердьте, що обидва сервіси в одному записі `networks:` |
| `server` підключається до бази на `localhost`/`5432` замість `db`, або `Connection refused`, хоча `db` вже `(healthy)` | `application.yml` досі хардкодить JDBC URL замість того, щоб читати `${DB_HOST}`/`${DB_PORT}`/`${DB_NAME}` — див. §5 |
| `db` не проходить healthcheck, або `server` отримує `Connection refused` на правильному хості | У `db` відсутнє перевизначення `command: ["-p", "${DB_PORT}"]`, або в `pg_isready` у healthcheck бракує `-p ${DB_PORT}` — без цього Postgres усередині продовжує слухати стандартний `5432`, див. §3 |
| `db` ніколи не досягає `(healthy)` | `docker compose logs db` — перевірте, чи команда healthcheck відповідає вашій справжній версії образу |
| Дані зникають після `down && up` | Ви запустили `down -v`, що видаляє іменовані томи — використовуйте `-v` лише свідомо |
| `port is already allocated` | Інший контейнер (ваш або товариша по команді) уже зайняв цей порт хоста — `docker ps --format "table {{.Names}}\t{{.Ports}}"` |

## Ви закінчили, якщо

- [ ] `docker-compose.yml` запускає `server` + `db` у спільній мережі, `db` — на іменованому томі, з робочим healthcheck і `depends_on: condition: service_healthy`.
- [ ] `docker compose up -d --build` піднімає повністю робочий стек з чистого чекауту.
- [ ] У `db` немає блоку `ports:`, опублікованого на хост.
- [ ] Ваш `application.yml`/`.properties` формує JDBC URL із плейсхолдерів `${DB_HOST}`/`${DB_PORT}`/`${DB_NAME}`, а не захардкоджених локальних значень.
- [ ] Ви можете пояснити різницю між портом `db` усередині контейнера та портом, опублікованим на хост, і чому в `db` за замовчуванням немає жодного з них.
- [ ] Ваша група погодила окремі індекси студентів, і `PORTS.md` містить повний набір портів кожного учасника.
- [ ] Ваш `.env` використовує ваші виведені, непересічні порти.

## Додаткові матеріали

- [Docker Advanced](https://github.com/dmytro-ustynov/OS-helper/blob/main/Docker%20advanced.md) — більше про мережі, томи й обмеження ресурсів, ніж встигає це заняття.

## Наступне заняття

[Заняття 3 — SSH і спільна віртуальна машина](../lesson3-ssh-and-shared-vm/README-ua.md) бере цей самий `docker-compose.yml` і `PORTS.md` і запускає їх на реальній спільній машині.
