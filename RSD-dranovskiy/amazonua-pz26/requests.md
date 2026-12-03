# requests.md

## Додати коментар
POST http://localhost:8080/api/games/1/comments
Content-Type: application/json

{"author":"Alice","text":"Great game!"}

## Список коментарів (найновіші спершу)
GET http://localhost:8080/api/games/1/comments

## 404 — коментар до неіснуючої гри
POST http://localhost:8080/api/games/999/comments
Content-Type: application/json

{"author":"Alice","text":"Hi"}

## 400 — порожній текст
POST http://localhost:8080/api/games/1/comments
Content-Type: application/json

{"author":"Alice","text":""}

## Видалити коментар
DELETE http://localhost:8080/api/comments/{commentId}
