# Impulse backend

REST API для Android-клиента Impulse. Backend использует Spring Boot, Spring MVC, Spring Data JPA и PostgreSQL. Авторизация построена на серверной `HttpSession`: после входа клиент сохраняет cookie `JSESSIONID` и передаёт её в последующих запросах. JWT и стандартная конфигурация Spring Security не используются.

## Запуск

Нужны Java 25 и запущенный PostgreSQL. По умолчанию приложение использует локальный профиль и подключается к контейнеру на `localhost:5433`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/impulse
spring.datasource.username=impulse_user
spring.datasource.password=your_password
```

Задайте пароль через переменную `IMPULSE_DB_PASSWORD` либо измените `application-local.properties`. Не коммитьте настоящий пароль. Запуск из IntelliJ: запустите `ImpulseBackApplication`. Maven: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Сервис слушает порт `8080`. Hibernate в локальном режиме обновляет схему автоматически (`ddl-auto=update`).

Главная страница: <http://localhost:8080/>. Документация и интерактивная консоль: <http://localhost:8080/swagger-ui.html>, OpenAPI JSON: <http://localhost:8080/v3/api-docs>.

## Работа с API

Сначала вызовите `POST /api/auth/register` или `POST /api/auth/login`. Сохраните cookie `JSESSIONID`, которую вернул сервер, и передавайте её дальше. В Swagger UI включите сохранение cookie браузером; при работе через отдельный клиент запросы должны использовать cookie jar. Защищённые маршруты без авторизованной сессии возвращают `401`.

Большинство списков возвращает объект Spring `Page`: `content` содержит элементы, `number`, `size`, `totalElements` и `totalPages` описывают страницу. Используйте query параметры `page` (нумерация с нуля) и `size`.

## Endpoints

### Авторизация — `/api/auth`

| Метод и путь | Назначение | Ответ |
|---|---|---|
| `POST /register` | Создать пользователя; пароль сохраняется как BCrypt-хеш и сразу создаётся сессия | `201`, профиль без пароля |
| `POST /login` | Войти по телефону и паролю | `200`, профиль и `JSESSIONID`; неверные данные — `401` |
| `POST /logout` | Инвалидировать сессию | `204` |
| `GET /me` | Получить профиль текущей сессии | `200`, профиль без секретов |

Регистрация принимает `firstName`, `lastName`, `phone`, необязательный `email`, `password` (не менее 8 символов). Телефон и email уникальны.

### Пользователи — `/api/users`

| Метод и путь | Назначение |
|---|---|
| `GET /api/users?q=...&page=0&size=20` | Поиск по имени и фамилии |
| `GET /api/users/{id}` | Публичные поля профиля |
| `PUT /api/users/me` | Изменить свой профиль (`firstName`, `lastName`, `email`, `avatarUrl`, `description`) |
| `GET /api/users/{id}/followers` | Список подписчиков |
| `GET /api/users/{id}/following` | Список подписок |
| `POST /api/users/{id}/follow` | Подписаться (нельзя на себя) |
| `DELETE /api/users/{id}/follow` | Отписаться |

Друзья отдельно не хранятся: дружба означает взаимную подписку.

### Мероприятия — `/api/events`

`POST /api/events` создаёт событие. Тело: `title`, `description`, `startDateTime`, `endDateTime`, `address`, `latitude`, `longitude`, `imageUrl`, `visibility`. Видимость: `PUBLIC`, `PRIVATE`, `FOLLOWERS_AND_FRIENDS`, `FRIENDS_ONLY`.

| Метод и путь | Назначение |
|---|---|
| `GET /api/events?page=0&size=20` | Список событий |
| `GET /api/events/{id}` | Событие по ID |
| `PUT /api/events/{id}` / `DELETE /api/events/{id}` | Редактировать / удалить своё событие |
| `GET /api/events/users/{userId}` | События автора |
| `GET /api/events/users/{userId}/joined` | События, в которых пользователь участвует |
| `POST /api/events/{id}/join` / `DELETE /api/events/{id}/join` | Присоединиться / выйти |

### Публикации — `/api/news`

Создание и редактирование принимают `title`, `content`, `imageUrl`.

| Метод и путь | Назначение |
|---|---|
| `GET /api/news?page=0&size=20` | Лента публикаций |
| `POST /api/news` | Создать публикацию |
| `GET /api/news/{id}` | Получить публикацию |
| `PUT /api/news/{id}` / `DELETE /api/news/{id}` | Изменить / удалить свою публикацию |
| `GET /api/news/users/{id}` | Публикации пользователя |
| `POST /api/news/{id}/likes` / `DELETE /api/news/{id}/likes` | Поставить / убрать лайк; пара пользователь/публикация уникальна |
| `GET /api/news/{id}/comments?page=0&size=30` | Комментарии |
| `POST /api/news/{id}/comments` | Добавить комментарий (`content`) |
| `DELETE /api/news/comments/{id}` | Удалить свой комментарий |

### Чаты и сообщения — `/api/chats`

| Метод и путь | Назначение |
|---|---|
| `GET /api/chats` | Чаты текущего пользователя |
| `POST /api/chats/private/{userId}` | Создать личный чат или получить существующий (можно указать ID текущего пользователя, чтобы открыть чат с собой) |
| `POST /api/chats/groups` | Создать группу: `title`, `description`, `imageUrl`, `memberIds` |
| `GET /api/chats/{id}` | Получить чат (только участнику) |
| `GET /api/chats/{id}/image` | Получить изображение чата: перенаправляет на URL файла (только участнику; `404`, если изображения нет) |
| `POST /api/chats/{id}/image` | Загрузить изображение группы (multipart поле `file`, только создателю группы; JPEG/PNG до 5 МБ) |
| `POST /api/chats/{id}/members/{userId}` | Добавить участника группы (создателем) |
| `DELETE /api/chats/{id}/members/{userId}` | Удалить участника группы (создателем) |
| `DELETE /api/chats/{id}/members/me` | Выйти из группы |
| `GET /api/chats/{id}/messages?page=0&size=50` | История сообщений (только участнику) |
| `POST /api/chats/{id}/messages` | Отправить `{ "content": "...", "attachmentUrl": "..." }`; нужно указать текст или вложение |
| `DELETE /api/chats/messages/{id}` | Удалить своё сообщение |

### Формат ошибок

Ошибки API возвращают JSON с `timestamp`, `status`, `error`, `message`, `path`. Основные статусы: `400` — некорректные данные, `401` — нет сессии или неверный логин, `403` — недостаточно прав, `404` — ресурс не найден, `409` — конфликт (например, повторный лайк/участие). Валидация DTO выполняется на сервере.

## Структура кода

Код расположен в `com.example.impulseback`: `controller` обрабатывает HTTP, `service` содержит бизнес-логику, `repository` работает с JPA, `entity` описывает таблицы, `dto` формирует контракт API, `mapper` преобразует Entity в DTO, `config` содержит настройки сессии и BCrypt, `exception` — обработку ошибок. Контроллеры не возвращают JPA-сущности.

## Текущие ограничения

- Для локальной разработки включён `ddl-auto=update`; для развертывания потребуется миграционный инструмент.
- Списки мероприятий и новостей сейчас простые общие ленты; фильтрация ленты новостей по подпискам и фильтрация видимости событий на стороне SQL требуют дальнейшего улучшения.
- Для аватаров и обложек есть multipart endpoints: `POST /api/users/me/avatar`, `POST /api/events/{id}/cover`, `POST /api/news/{id}/cover`. Поле формы — `file`, принимаются JPEG/PNG размером до 5 МБ. Файлы сохраняются в `uploads/` (или `IMPULSE_UPLOAD_DIR`) и отдаются по `/uploads/...`. Загрузка вложений сообщений пока не реализована; для них доступно только поле URL.
- Набор автоматических тестов и ручная проверка сценариев в Swagger ещё не выполнены.
