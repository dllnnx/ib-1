# Лабораторная работа №1: Разработка защищенного REST API с интеграцией в CI/CD

REST API на **Java + Spring Boot** с аутентификацией по JWT, хэшированием паролей bcrypt,
защитой от SQL-инъекций и XSS, а также с **CI/CD pipeline** в GitHub Actions,
который автоматически запускает статический анализатор кода (**SAST**) и проверку
зависимостей на известные уязвимости (**SCA**) при каждом push и pull request.

## Стек технологий

| Компонент | Технология |
|---|---|
| Язык | Java 17 |
| Фреймворк | Spring Boot 4.1 |
| Аутентификация | JWT |
| Хэширование паролей | BCrypt (`BCryptPasswordEncoder`) |
| Сборка | Maven |
| SAST | SpotBugs + FindSecBugs |
| SCA | OWASP Dependency-Check |


## Описание API

| Метод | Путь | Доступ | Описание |
|---|---|---|---|
| POST | `/auth/login` | публичный | аутентификация, выдача JWT |
| GET | `/api/data` | только с JWT | получение данных - список постов |
| POST | `/api/posts` | только с JWT | создание поста |

### Примеры запросов

**1. Вход - получение JWT**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "password": "alicepass123"}'
```

Ответ `200 OK`:

```json
{"token": "eyJhbGciOiJIUzI1NiJ9...", "tokenType": "Bearer", "expiresInSeconds": 3600}
```

**2. Защищtнный эндпоинт с токеном - список постов**

```bash
curl http://localhost:8080/api/data -H "Authorization: Bearer <TOKEN>"
```

Ответ `200 OK` - список постов:

```json
[
  {"id": 1, "title": "Welcome to the secure API",
   "content": "This post contains &lt;b&gt;HTML tags&lt;/b&gt; ...",
   "author": "alice", "createdAt": "..."}
]
```

**3. Тот же запрос без токена**

```bash
curl http://localhost:8080/api/data
```

Ответ `401 Unauthorized`: `{"error": "Unauthorized: missing or invalid JWT token"}`

**4. Вход с неверным паролем**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "password": "wrongpassword"}'
```

Ответ `401 Unauthorized`: `{"error": "Invalid username or password"}`

**5. Создание поста с XSS-нагрузкой**

```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"title": "demo", "content": "<script>alert(1)</script> hello"}'
```

Ответ `201 Created` — HTML-теги экранированы, скрипт безвреден:

```json
{"id": 3, "title": "demo", "content": "&lt;script&gt;alert(1)&lt;/script&gt; hello", "author": "alice", ...}
```

## Реализованные меры защиты

### 1. Защита от SQL-инъекций

Доступ к данным реализован через **Spring Data JPA / Hibernate**. Запросы генерируются из имен методов (`findByUsername`,
`findAllByOrderByCreatedAtDesc`) и выполняются как **prepared statements**: значения передаются отдельными параметрами JDBC, а не
подставляются в строку SQL. В проекте нет ни одной конкатенации строк для
формирования SQL - инъекция невозможна по построению. Попытка входа с логином
`alice' OR '1'='1` возвращает `401` - строка не найдена в БД.

### 2. Защита от XSS

- Все пользовательские данные (заголовок и текст поста) **экранируются** функцией
  `HtmlUtils.htmlEscape(...)` при сохранении: символы `< > & " '`
  превращаются в HTML-сущности, `<script>` становится неактивным текстом.
- Ответы отдаются в формате `application/json`; JSON-сериализатор (Jackson)
  дополнительно экранирует спецсимволы.

### 3. Защита от Broken Authentication

- JWT-токен: при успешном входе `POST /auth/login` возвращает JWT, подписанный
  HMAC-SHA256. Срок действия токена - 1 час. 
- Фильтр `JwtAuthenticationFilter` выполняется перед каждым запросом, извлекает токен из заголовка
  `Authorization: Bearer <token>`, проверяет подпись и срок действия и помещает
  аутентификацию в `SecurityContext`. Конфигурация `SecurityConfig` разрешает
  анонимный доступ только к `/auth/**`, все остальные пути требуют валидный JWT.
- Хэширование паролей: пароли хранятся только в виде **bcrypt-хэша**
  (`BCryptPasswordEncoder` со случайной солью). В БД и в ответах API пароль в открытом виде не появляется;
  при входе `passwordEncoder.matches()` сравнивает введённый пароль с хэшем.

### 4. Дополнительные меры

- Валидация ввода: непустые поля логина/пароля, ограничения
  на длину заголовка и текста поста (`400 Bad Request` при нарушениях).
- Единый обработчик ошибок `GlobalExceptionHandler` - все ошибки возвращаются
  в JSON без деталей внутренней реализации.

## Скриншоты отчетов

### Отчет SAST - SpotBugs + FindSecBugs

![SAST report](docs/images/sast.png)

### Отчет SCA - OWASP Dependency-Check

![SCA report](docs/images/sca.png)
