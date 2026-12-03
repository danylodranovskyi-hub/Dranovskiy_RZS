# requests.md

## Сторінка 0
GET http://localhost:8080/api/games/page?page=0&size=5&sort=id,asc

## Сторінка 1
GET http://localhost:8080/api/games/page?page=1&size=5&sort=id,asc

## Фільтр за жанром
GET http://localhost:8080/api/games/page?genre=RPG&page=0&size=5

## Створення
POST http://localhost:8080/api/games
Content-Type: application/json

{"title":"Hades","genre":"Roguelike","price":24.99,"description":"Action roguelike"}
