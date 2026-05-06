# Notification System

This project is a notification system that allows users to send messages by category through different communication channels.

## Frameworks and Tools

- Java 21
- Spring Boot 3.3.5
- Spring Web for REST endpoints
- Spring Validation for request validation
- Spring Data JPA for SQL persistence in the `dev` profile
- Flyway for database migrations and seed data
- H2 Database for the SQL development environment
- Maven for dependency management and running the application
- JUnit 5 and Spring Boot Test for automated tests
- Plain HTML, CSS, and JavaScript for the web UI

## Project Structure

```text
src/main
├── java/com/example/notificationsystem
│   ├── NotificationSystemApplication.java
│   ├── adapter
│   │   ├── strategy
│   │   │   ├── EmailNotificationStrategy.java
│   │   │   ├── PushNotificationStrategy.java
│   │   │   └── SmsNotificationStrategy.java
│   │   ├── persistence
│   │   │   ├── InMemoryCategoryRepository.java
│   │   │   ├── InMemoryNotificationLogRepository.java
│   │   │   ├── InMemoryUserRepository.java
│   │   │   └── jpa
│   │   │       ├── JpaCategoryRepository.java
│   │   │       ├── JpaNotificationLogRepository.java
│   │   │       ├── JpaUserRepository.java
│   │   │       ├── entity
│   │   │       └── repository
│   │   └── web
│   │       ├── ApiExceptionHandler.java
│   │       ├── CorrelationIdFilter.java
│   │       └── dto
│   │           ├── NotificationLogResponse.java
│   │           ├── SendNotificationRequest.java
│   │           └── SendNotificationResponse.java
│   ├── application
│   │   ├── controller
│   │   │   └── NotificationController.java
│   │   ├── domain
│   │   │   ├── enums
│   │   │   │   └── NotificationChannel.java
│   │   │   └── model
│   │   │       ├── CategoryOption.java
│   │   │       ├── NotificationLog.java
│   │   │       └── User.java
│   │   ├── exception
│   │   ├── port
│   │   └── service
│   └── config
└── resources
    ├── application.yml
    ├── application-local.yml
    ├── application-dev.yml
    ├── db/migration
    │   ├── V1__create_notification_schema.sql
    │   ├── V2__insert_catalogs_and_users.sql
    │   └── V3__insert_notification_logs.sql
    └── static
        └── index.html
```

## Persistence Profiles

The default profile is `local`.

| Profile | Persistence | Data source |
| --- | --- | --- |
| `local` | In-memory repositories | `application-local.yml` |
| `dev` | SQL repositories with JPA | H2 database migrated by Flyway |

### Local Data

Local users are configured in `src/main/resources/application-local.yml` under `app.users`:

| User | Categories | Channels |
| --- | --- | --- |
| Moises Aguilar | SPORTS, MOVIES | EMAIL, SMS |
| Marco Juarez | FINANCE | EMAIL, PUSH |
| Carla Gomez | SPORTS, FINANCE | SMS, PUSH |
| Carmen Rosas | MOVIES | PUSH |

### SQL Dev Data

The `dev` profile uses SQL instead of the in-memory repositories.

Flyway creates and seeds:

- `categories`
- `notification_channels`
- `users`
- `user_categories`
- `user_notification_channels`
- `notification_logs`

Relationship map:

```text
users
├── id PK
├── name
├── email UNIQUE
├── phone
└── active

categories
├── code PK
└── name

notification_channels
├── code PK
└── name

user_categories
├── user_id PK, FK -> users.id
└── category_code PK, FK -> categories.code

user_notification_channels
├── user_id PK, FK -> users.id
└── channel_code PK, FK -> notification_channels.code

notification_logs
├── id PK
├── request_id
├── user_id FK -> users.id
├── user_name
├── category_code FK -> categories.code
├── channel_code FK -> notification_channels.code
├── message
├── created_at
├── success
└── failure_reason
```

`notification_logs` is seeded only by the SQL migrations.

Useful query in the H2 console:

```sql
SELECT id, request_id, user_name, category_code, channel_code, message, created_at, success
FROM notification_logs
ORDER BY created_at DESC;
```

## Run

Run local/in-memory mode:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Run dev/SQL mode:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Open the UI:

```text
http://localhost:8080
```

When using the `dev` profile, the H2 console is available at:

```text
http://localhost:8080/h2-console
```

Use this JDBC URL:

```text
jdbc:h2:mem:notifications
```

The UI lets you:

- choose a category loaded dynamically from `/categories`
- write and send a message
- see a compact delivery summary
- view recent logs in a simple table
- see recipient names in the history instead of raw user IDs
- In `local`, `/categories` is built from `application-local.yml`.
- In `dev`, `/categories` is read from the SQL `categories` table.
- The UI updates from `/categories`, so adding a new category does not require editing `index.html`.

## API

Send a notification:

```bash
curl -X POST http://localhost:8080/notifications \
  -H "Content-Type: application/json" \
  -d '{"category":"SPORTS","message":"Team wins the final"}'
```

Read logs (supports pagination):

```bash
curl http://localhost:8080/logs
curl "http://localhost:8080/logs?page=0&size=5"
```

Read categories:

```bash
curl http://localhost:8080/categories
```

Each log entry includes both `userId` and `userName`. The UI displays `userName` in the `Person` column.

Example log response:

```json
[
  {
    "requestId": "my-request-123",
    "userId": 1,
    "userName": "Moises Aguilar",
    "category": "SPORTS",
    "channel": "EMAIL",
    "message": "Team wins the final",
    "timestamp": "2026-05-04T23:50:00Z",
    "success": true,
    "failureReason": null
  }
]
```

## Tests

```bash
mvn test
```

Coverage includes:

- `NotificationService` — multiple channels, category filtering, failure handling, empty subscribers
- `EmailNotificationStrategy` — valid address, invalid format, missing TLD
- `SmsNotificationStrategy` — valid phone, blank phone
- `PushNotificationStrategy` — always succeeds
- `NotificationController` — 202 on success, 400 on missing/invalid fields, dynamic categories, paginated logs with recipient names

## Adding a New Channel

1. Add a new value to the `NotificationChannel` enum
2. Create a class in `adapter/strategy/` implementing `NotificationStrategy`
3. Annotate it with `@Component`

Spring injects it into `NotificationStrategyResolver` automatically, no other changes needed.

---

## SQL Implementation Notes

The architecture keeps the code independent of infrastructure. The ports (`UserRepository`, `NotificationLogRepository`) are interfaces, and the SQL implementation lives behind them in `adapter/persistence/jpa`.

The `dev` profile uses:

- `spring-boot-starter-data-jpa`
- `flyway-core`
- H2 in PostgresSQL compatibility mode
- `ddl-auto: validate`

Hibernate validates the schema, but Flyway owns all table creation and seed data.

### Migrating Dev SQL To PostgresSQL

The JPA adapters and Flyway migrations are already isolated. To use PostgresSQL instead of H2:

1. Add the PostgresSQL runtime driver to `pom.xml`:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Change the `dev` datasource:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/notifications
    username: ${DB_USER}
    password: ${DB_PASS}
```

3. Keep Flyway enabled and keep `ddl-auto: validate`.

### Profile Ownership

Repository beans are selected by profile:

- `InMemoryUserRepository` and `InMemoryNotificationLogRepository` use `@Profile("local")`
- `JpaUserRepository` and `JpaNotificationLogRepository` use `@Profile("dev")`

### Replacing in-memory storage with MongoDB

Same pattern as JPA, only the adapter changes:

1. Add `spring-boot-starter-data-mongodb` to `pom.xml`.
2. Create a `@Document` class and a `MongoRepository` interface in `adapter/persistence/`.
3. Implement `UserRepository` and `NotificationLogRepository` using the Mongo repository.
4. Configure the connection in `application-prod.yml`:

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/notifications
```

### What never changes

Regardless of the database chosen, the following files require zero modifications:

- `UserRepository.java` and `NotificationLogRepository.java` (ports)
- `NotificationService.java` (business logic)
- All application domain classes (`User`, `NotificationLog`, `CategoryOption`, etc.)
- All unit tests