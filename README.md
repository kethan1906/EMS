# Employee Management System

## Overview

Employee Management System is a REST API for managing employees, built with Spring Boot, Spring Data JPA and Hibernate. It covers CRUD operations, a derived query method, first- and second-level caching, asynchronous execution with `@Async`, validation and consistent error responses.

## Problem Statement

Employee records kept in spreadsheets are hard to validate, share and query. This project provides one
validated REST API over a MySQL database for storing, updating and searching employee records.

## Key Features

- Create, read, update and delete employees (`/employee/...`).
- Find employees earning more than a given salary (Spring Data derived query).
- Bean Validation on every request body (name required, age 18-100, salary required, a whole number and not negative).
- Errors returned as [RFC 9457 problem details](https://www.rfc-editor.org/rfc/rfc9457) JSON with the right status code (400, 404, 503, 500).
- Hibernate **second-level cache** (Ehcache 3 through JCache) for the `Employee` entity.
- A **first-level cache** example (`EmployeeService.demonstrateFirstLevelCache`), proved by a test.
- `GET /employee/all` runs on a background thread with `@Async` and is returned to Spring MVC as a `CompletableFuture`.
- Database credentials come from environment variables or a local `.env` file, never from source code.

## Technology Stack

| Purpose | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.5.16 (Web, Data JPA, Validation) |
| ORM | Hibernate 6 (managed by Spring Boot) |
| Database | MySQL 8 (runtime), H2 in-memory (tests only) |
| Second-level cache | `hibernate-jcache` + Ehcache 3 (`jakarta` build) |
| Build | Maven, via the Maven Wrapper (`mvnw`) |
| Tests | JUnit 5, Mockito, AssertJ, Spring MockMvc |

## Screenshots

This project is a REST API with no web page, so there are no interface screenshots. See the [API Reference](#api-reference) for example requests and responses.

## System Architecture

```
HTTP client
  -> EmployeeController        (controller)  request mapping, @Valid, status codes
  -> EmployeeService(Impl)     (service)     business rules, transactions, @Async
  -> EmployeeRepository        (repository)  Spring Data JPA (CrudRepository)
  -> Employee                  (entity)      table emp_table, L2-cacheable
  -> MySQL

GlobalExceptionHandler (exception) turns exceptions into problem-detail JSON.
```

## Project Structure

```text
EMS/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/wrapper/       Maven Wrapper (downloads Maven 3.9.11 on first use)
├── .env.example                        template for local database settings
└── src/
    ├── main/java/com/example/demo/
    │   ├── EmployeeManagementSystemApplication.java   entry point, @EnableAsync
    │   ├── controller/EmployeeController.java
    │   ├── dto/EmployeeDTO.java                        create-request body
    │   ├── entity/Employee.java
    │   ├── entity/WholeNumberDeserializer.java         rejects decimal salaries
    │   ├── exception/EmployeeNotFoundException.java
    │   ├── exception/GlobalExceptionHandler.java
    │   ├── repository/EmployeeRepository.java
    │   └── service/EmployeeService.java, EmployeeServiceImpl.java
    ├── main/resources/application.properties
    └── test/
        ├── java/com/example/demo/...                  unit and integration tests
        └── resources/application-test.properties      H2 settings for tests
```

## Getting Started

### Prerequisites

- JDK 17 or newer (`java -version`).
- MySQL 8 running locally (or anywhere reachable) for running the application. Not needed for the tests.
- Internet access on the first build, so the wrapper can download Maven and the dependencies.

### Installation

```bash
git clone https://github.com/kethan1906/EMS.git
cd EMS
./mvnw -v                # Windows: mvnw.cmd -v
```

If `./mvnw` says "Permission denied", run `chmod +x mvnw` once.

### Configuration

The application reads these settings from environment variables, or from a `.env` file in the project root
(copy `.env.example` to `.env`). Real environment variables win over `.env`.

| Variable | Required | Default | Meaning |
| --- | --- | --- | --- |
| `DB_USERNAME` | yes | none | MySQL user |
| `DB_PASSWORD` | yes | none | MySQL password |
| `DB_URL` | no | `jdbc:mysql://localhost:3306/emp_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | JDBC URL |
| `JPA_DDL_AUTO` | no | `update` | Hibernate schema handling |
| `JPA_SHOW_SQL` | no | `true` | Print SQL statements (useful to watch the caches work) |

If `DB_USERNAME` or `DB_PASSWORD` is missing, startup fails, but the error does not name the variable: the log
ends with `Unable to determine Dialect without JDBC metadata`. The same message appears when MySQL is not running
or the credentials are wrong, so check all three. The first `SqlExceptionHelper` error in the log shows the
underlying database error.

`.env` is read from the directory you start the application in, so start it from the project root. `.env` is
git-ignored; never commit real passwords.

### Database setup

```sql
CREATE DATABASE emp_db;
CREATE USER 'emp_app'@'localhost' IDENTIFIED BY 'choose-a-password';
GRANT ALL PRIVILEGES ON emp_db.* TO 'emp_app'@'localhost';
```

Hibernate creates or updates the `emp_table` table on startup (`JPA_DDL_AUTO=update`).

### Running the application

```bash
cp .env.example .env      # Windows: copy .env.example .env   (then fill in DB_USERNAME and DB_PASSWORD)
./mvnw spring-boot:run    # Windows: mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. Alternatively build a JAR with `./mvnw package` and run
`java -jar target/EmployeeManagementSystem-0.0.1-SNAPSHOT.jar` (with the variables set).

## API Reference

JSON field names are unchanged from the original project: create requests use `fullName`, while
responses and update requests use `empid` and `name`.

`salary` is required when creating and updating, and must be a whole number from 0 to 2147483647. A missing,
`null` or decimal salary such as `50000.99` is rejected with `400` (`50000.0` is accepted as `50000`).

| Method | Endpoint | Body / parameters | Success | Errors |
| --- | --- | --- | --- | --- |
| `POST` | `/employee/add` | `{"fullName":"Asha Rao","age":29,"salary":65000}` | `201` employee | `400` validation |
| `GET` | `/employee/get/{empid}` | | `200` employee | `404` unknown id, `400` non-numeric id |
| `GET` | `/employee/getBySalGt/{sal}` | | `200` list with salary > `sal` | `400` non-numeric |
| `PUT` | `/employee/update` | `{"empid":1,"name":"Asha R","age":30,"salary":70000}` | `200` employee | `400` validation or missing `empid`, `404` unknown id |
| `DELETE` | `/employee/delete?empid=1` | | `200` `{"message":"Employee with id 1 was deleted."}` | `404` unknown id, `400` missing parameter |
| `GET` | `/employee/all` | | `200` list (served asynchronously) | |

Example:

```bash
curl -X POST localhost:8080/employee/add -H "Content-Type: application/json" \
     -d '{"fullName":"Asha Rao","age":29,"salary":65000}'
curl localhost:8080/employee/get/1
curl -X PUT localhost:8080/employee/update -H "Content-Type: application/json" \
     -d '{"empid":1,"name":"Asha Rao","age":30,"salary":70000}'
curl "localhost:8080/employee/getBySalGt/50000"
curl -X DELETE "localhost:8080/employee/delete?empid=1"
```

Error example (`GET /employee/get/99`):

```json
{"title":"Employee not found","status":404,"detail":"Employee with id 99 was not found."}
```

(Spring may add the standard `type` and `instance` fields as well.)

Validation example (`POST /employee/add` with a blank name and age 12):

```json
{"title":"Validation failed","status":400,"detail":"The request contains invalid fields.",
 "errors":{"fullName":"must not be blank","age":"must be at least 18"}}
```

## Implementation Details

### Caching and async execution

- **First-level cache** (always on): inside one transaction Hibernate returns the same object for the same id
  without a second `SELECT`. `demonstrateFirstLevelCache(id)` loads an employee twice in one
  `@Transactional` method; `EmployeeCachingTest` checks that only one SQL statement runs.
- **Second-level cache**: `Employee` is `@Cacheable` with `READ_WRITE` concurrency. After the first load,
  later transactions read it from Ehcache. `EmployeeCachingTest` checks one miss, one put, one hit, one SQL statement.
- **Async**: `@EnableAsync` on the application class turns `@Async` on. `getAllEmployees()` runs on a thread
  named `emp-async-N` and returns a `CompletableFuture`, which Spring MVC completes when the data is ready.

## Testing

```bash
./mvnw test               # Windows: mvnw.cmd test
```

Tests use an in-memory H2 database (profile `test`), so no MySQL is needed.

| Test class | What it checks |
| --- | --- |
| `EmployeeServiceImplTest` | Service rules with a mocked repository: lookup by requested id, 404s, update never inserts, delete of unknown id |
| `EmployeeRepositoryTest` | Save, find, delete and the salary query against H2 |
| `EmployeeControllerIntegrationTest` | Every endpoint over HTTP (MockMvc): status codes, JSON, validation errors, async `/all` |
| `EmployeeSalaryValidationTest` | Missing, null and decimal salaries are rejected on create and update, and stored data is kept |
| `EmployeeCachingTest` | First-level and second-level cache behaviour, measured with Hibernate statistics |
| `EmployeeAsyncTest` | `getAllEmployees()` really runs on an `emp-async-` thread |
| `EmployeeManagementSystemApplicationTests` | The Spring context starts |

## Limitations

- No authentication or authorization: anyone who can reach the API can change data.
- No pagination on `/employee/all` and `/employee/getBySalGt`.
- Schema is managed by `ddl-auto=update`, not by migrations (Flyway/Liquibase).
- The second-level cache uses Ehcache defaults (no `ehcache.xml` size limits); fine for learning, tune before production.
- There is no web front end; use `curl`, Postman or similar.

## Future Improvements

These are **not implemented**.

- Authentication and roles with Spring Security.
- Pagination and sorting on list endpoints.
- Flyway or Liquibase migrations instead of `ddl-auto=update`.
- OpenAPI/Swagger documentation.
- A web front end.

## Author

**M. Srinikethan**  
B.Tech, Data Science  
VNR Vignana Jyothi Institute of Engineering and Technology (VNR VJIET)  
GitHub: [@kethan1906](https://github.com/kethan1906)
