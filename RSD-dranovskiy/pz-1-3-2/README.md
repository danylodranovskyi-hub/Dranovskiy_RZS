# ПЗ 1/3 · Форма створення зони в SENTINEL

Варіант **2** — ендпойнт `POST /v1/zones`.

## Файли

- `form.html` — форма без JavaScript: `method="post"`, `action="http://localhost:8080/v1/zones"`;
- `styles.css` — оформлення;
- `REQUIREMENTS.md` — таблиця виявлених вимог API (вимога — спосіб виявлення — відповідь сервера).

## Запуск

```bash
# 1. SENTINEL
cd sentinel
npm install
npm run dev

# 2. Відкрити pz-1-3-2/form.html у браузері
```

Перевірка: <http://localhost:8080/health> → `{"status":"ok"}`.

## Як перевіряти

1. Надіслати порожню форму — браузер зупинить через `required`.
2. Створити зону з трьома точками — після `303` в адресному рядку буде
   `http://localhost:8080/v1/zones/zon-XXXX` (JSON створеного запису).
3. Перезавантажити сторінку — дубль не створюється (POST → redirect → GET).
4. Відкрити `http://localhost:8080/v1/zones` і знайти створену зону.

## Рішення

- `name` — `required`; `maxlength="120"` — обмеження форми, сервер довжину не перевіряє.
- `kind` — `select` з чотирма дозволеними значеннями; `aoi` за замовчуванням.
- `polygon` — `textarea` з `pattern`, який вимагає щонайменше три пари
  `довгота,широта`. Географічні межі сервер не перевіряє, тому форма не
  вдає, що перевіряє їх: у `REQUIREMENTS.md` це зафіксовано.
- `rules[alertOnEntry]` — checkbox; увімкнений → `on` → `true`.
- Кнопка — `<button type="submit">`; жодного JavaScript.
