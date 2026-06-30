# Shorty

A simple URL shortener built with Spring Boot 3 and PostgreSQL. Create short codes
for long URLs, redirect through them, and track how many times each link is accessed.

## Tech stack

- Java 21
- Spring Boot 3.4 (Web, Data JPA, Validation)
- PostgreSQL (production) / H2 in-memory (tests)
- Gradle wrapper
- Lombok

## Requirements

- JDK 21
- A running PostgreSQL instance (or set the environment variables below to point at one)

## Configuration

The datasource is configured via environment variables (with local defaults):

| Variable      | Default                                   |
|---------------|-------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/shorty` |
| `DB_USERNAME` | `postgres`                                |
| `DB_PASSWORD` | `postgres`                                |
| `SERVER_PORT` | `8080`                                    |

Create the database before the first run:

```bash
createdb shorty
```

The schema is created/updated automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

## Running

```bash
./gradlew bootRun
```

Or build and run the jar:

```bash
./gradlew bootJar
java -jar build/libs/Shorty-0.0.1-SNAPSHOT.jar
```

## API

### Create a short link

```bash
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://example.com/some/long/path"}'
```

```json
{
  "shortCode": "Mf1SDo6z",
  "shortUrl": "http://localhost:8080/Mf1SDo6z",
  "originalUrl": "https://example.com/some/long/path"
}
```

The `url` field is required and must be a valid URL, otherwise the API returns `400`.

### Redirect

```bash
curl -i http://localhost:8080/Mf1SDo6z
```

Returns `302 Found` with the `Location` header set to the original URL. Each redirect
increments the link's access counter. Unknown codes return `404`.

### Link stats

```bash
curl http://localhost:8080/stats/Mf1SDo6z
```

```json
{
  "shortCode": "Mf1SDo6z",
  "originalUrl": "https://example.com/some/long/path",
  "accessCount": 12,
  "createdAt": "2026-06-30T02:20:28.425698"
}
```

## Endpoints

| Method | Path                | Description                                  |
|--------|---------------------|----------------------------------------------|
| `POST` | `/shorten`          | Create a short link for a URL                 |
| `GET`  | `/{shortCode}`      | Redirect (302) to the original URL            |
| `GET`  | `/stats/{shortCode}`| Return the link metadata and access count     |

## Notes on correctness

- **Unique short codes under concurrency:** generation relies on the unique constraint
  plus a retry on constraint violation instead of a check-then-insert, avoiding a race
  between concurrent creations.
- **Access counting under concurrency:** the counter is incremented with an atomic
  SQL `UPDATE ... SET access_count = access_count + 1`, so concurrent redirects never
  lose counts.

## Tests

```bash
./gradlew test
```

Tests run against an in-memory H2 database, so no PostgreSQL instance is needed.
