# requests.md

## Page 0
GET http://localhost:8080/api/games/page?page=0&size=5&sort=id,asc

## Page 1
GET http://localhost:8080/api/games/page?page=1&size=5&sort=id,asc

## Search
GET http://localhost:8080/api/games/search?q=adventure+quests

## Filter
GET http://localhost:8080/api/games/page?genre=RPG&page=0&size=5
