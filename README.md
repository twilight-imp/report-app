# report-app

Дипломный проект, выполненный для АО «НИИАС»

Веб-приложение для автоматизации подготовки отчётной документации: собирает отчёты по данным аналитической БД, строит графики, генерирует текстовые описания через GigaChat и сохраняет готовые документы в PDF и DOCX.

## Возможности

- конструктор отчёта: выбор наборов данных, периода и графиков, формат вывода PDF/DOCX;
- графики по аналитической PostgreSQL-базе и встраивание диаграмм в документ;
- текстовые описания к графикам через GigaChat;
- хранение готовых файлов и скачивание из истории;
- история отчётов: фильтры, архивирование и восстановление;
- отчёты по расписанию (месяц, квартал, полугодие, год) и уведомления о завершении или ошибке;
- авторизация через Keycloak (OIDC);

## Архитектура

Backend – Spring Boot, гексагональная архитектура. Frontend – SPA на React + TypeScript + Vite.

## Стек

Java 21, Spring Boot 4, Spring Security (OAuth2), Spring Data JPA, PostgreSQL, MinIO, Apache POI, PDFBox, XChart, Spring AI (GigaChat), React, TypeScript, Vite, Keycloak, Nginx, Docker Compose, Prometheus, Grafana, JUnit, Actuator.

## Docker Compose

В `report-backend/docker-compose.yml`:

- **postgres** (`5433`) – БД метаданных `report_db`
- **minio** (`9000`, консоль `9001`) – файлы отчетов
- **keycloak** (`8180`) – вход пользователей
- **nginx** (`8088`) – собранный фронт и прокси `/api` на бэкенд `:8080`
- **prometheus** (`9090`) – метрики
- **grafana** (`3000`) – дашборды, `admin` / `admin`

Поднять все сразу 

```bash
cd report-backend
docker compose up -d
```

Важно поднять `postgres`, `minio`, `keycloak`. Nginx – если нужен фронт на `:8088`. Prometheus и Grafana – по желанию.

## Как запустить

**1.** Поднять нужные контейнеры.

**2.** Создать таблицы в БД метаданных: один раз выполнить  
`report-backend/src/main/resources/db/schema.sql` на базе `report_db` .

**3.** Прописать настройки под свою среду:

- `report-backend/src/main/resources/application.properties` – подключение к БД метаданных и аналитической БД
- `report-backend/src/main/resources/application-local.properties.example` – пример файла с ключом GigaChat (создать `application-local.properties` по образцу)
- `report-frontend/.env.example` – пример для разработки
- `report-frontend/.env.production.example` – пример для сборки фронта под nginx

**4.** Запустить бэкенд `ReportBackendApplication`.  
Если нужен вход через Keycloak – активный профиль `keycloak`.  
http://localhost:8080

**5.** Запустить фронт:

```bash
cd report-frontend
npm install
npm run dev
```

http://localhost:5173  
Тестовый пользователь Keycloak: `analyst` / `analyst`

## Вариант через nginx (порт 8088)

Собрать фронт (`npm run build`, настройки – по `.env.production.example`), поднять nginx:

```bash
cd report-backend
docker compose up -d nginx
```

http://localhost:8088 – бэкенд при этом работает на `:8080` (nginx только проксирует API и отдаёт статику).

