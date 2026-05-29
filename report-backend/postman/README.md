# Postman — автопроверка API

## Импорт

1. Postman → **Import** → файл `Report-API.postman_collection.json`.
2. Убедись, что backend запущен: `http://localhost:8080` (профиль **local**, без Keycloak).

## Автопрогон

1. Открой коллекцию **Report API (диплом)**.
2. **Run** (Collection Runner) → Run Report API.
3. Внизу — сколько тестов прошло (зелёные галочки).

`reportId` после создания отчёта подставляется в следующие запросы сам.

## Скрин для ВКР

Сделай скрин **Collection Runner** с итогом `X/X tests passed` или один запрос **POST create report** с Tests (зелёные).

## Keycloak

Если backend с профилем `keycloak`, в коллекции добавь Authorization → Bearer Token.

## CLI (необязательно)

```bash
npx newman run postman/Report-API.postman_collection.json
```
