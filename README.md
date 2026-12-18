# Employee Management System

A REST API for managing employee records, built with Java, Spring Boot, Spring Data JPA, Hibernate and MySQL. It supports creating, reading, updating and deleting employees, filtering by salary, and uses Hibernate's second-level cache (JCache/Ehcache) for the `Employee` entity.

## Features

- Create, read, update and delete employees
- List all employees
- Find employees whose salary is greater than a given amount (Spring Data JPA derived query)
- Controller → Service → Repository layering, with a DTO for create requests
- Hibernate second-level caching of `Employee` entities via JCache/Ehcache
- A first-level cache demonstration in the get-by-ID path (two lookups in one transaction, one SQL query)

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.5.5 (Spring Web, Spring Data JPA) |
| ORM | Hibernate |
| Database | MySQL |
| Caching | Hibernate JCache + Ehcache |
| Build | Maven (wrapper included) |

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── EmployeeManagementSystemApplication.java   # entry point
│   │   ├── controller/EmployeeController.java         # REST endpoints under /employee
│   │   ├── dto/EmployeeDTO.java                       # request body for creating an employee
│   │   ├── entity/Employee.java                       # JPA entity (table emp_table), L2-cacheable
│   │   ├── jdbcCrud/EmployeeRepo.java                 # Spring Data CrudRepository
│   │   └── service/
│   │       ├── EmployeeService.java
│   │       └── EmployeeServiceImpl.java
│   └── resources/application.properties
└── test/java/com/example/demo/
    └── EmployeeManagementSystemApplicationTests.java  # Spring context test
```

## Prerequisites

- Java 17 or newer
- A running MySQL server

Maven does not need to be installed; the project includes the Maven wrapper (`mvnw`, `mvnw.cmd`).

## Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/kethan1906/EMS.git
   cd EMS
   ```

2. Create the database:

   ```sql
   CREATE DATABASE emp_db;
   ```

3. Configure the connection. The defaults in `src/main/resources/application.properties` are `jdbc:mysql://localhost:3306/emp_db`, user `root`, password `root`. Override them with environment variables instead of editing the file:

   | Variable | Default |
   | --- | --- |
   | `DB_URL` | `jdbc:mysql://localhost:3306/emp_db?useSSL=false` |
   | `DB_USERNAME` | `root` |
   | `DB_PASSWORD` | `root` |

   Hibernate creates and updates the `emp_table` table automatically (`spring.jpa.hibernate.ddl-auto=update`).

## Running

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`. SQL statements are printed to the console (`spring.jpa.show-sql=true`).

## API Endpoints

Base path: `/employee`

| Method | Endpoint | Description | Success status |
| --- | --- | --- | --- |
| `POST` | `/employee/add` | Create an employee | `201 Created` |
| `GET` | `/employee/get/{empid}` | Get one employee by ID (`404` if not found) | `200 OK` |
| `GET` | `/employee/all` | List all employees | `200 OK` |
| `GET` | `/employee/getBySalGt/{sal}` | Employees with salary greater than `sal` | `200 OK` |
| `PUT` | `/employee/update` | Update an employee | `200 OK` |
| `DELETE` | `/employee/delete?empid={id}` | Delete an employee | `200 OK` |

The create request uses `fullName`; responses and the update request use the entity's field names `empid` and `name`.

**Create** – `POST /employee/add`

```json
{
  "fullName": "John Doe",
  "age": 25,
  "salary": 60000
}
```

Response (`201 Created`):

```json
{
  "empid": 1,
  "name": "John Doe",
  "age": 25,
  "salary": 60000
}
```

**Update** – `PUT /employee/update`

```json
{
  "empid": 1,
  "name": "John Doe",
  "age": 26,
  "salary": 70000
}
```

Example with curl:

```bash
curl -X POST http://localhost:8080/employee/add \
  -H "Content-Type: application/json" \
  -d '{"fullName": "John Doe", "age": 25, "salary": 60000}'

curl http://localhost:8080/employee/get/1
curl http://localhost:8080/employee/getBySalGt/50000
curl -X DELETE "http://localhost:8080/employee/delete?empid=1"
```

## Caching

- **Second-level cache:** `Employee` is annotated with `@Cacheable` and `@Cache(usage = READ_WRITE)`, and `application.properties` enables Hibernate's second-level cache with `JCacheRegionFactory` (Ehcache as the JCache provider).
- **First-level cache demo:** `GET /employee/get/{empid}` loads the same employee twice inside one `@Transactional` service method. With SQL logging on, only the first lookup issues a `SELECT`; the second is served from the persistence context.

## Tests

```bash
./mvnw test
```

The included test (`contextLoads`) starts the full Spring context, so it needs the MySQL database from the setup steps to be reachable.

## Development Status

**Completed.** The CRUD endpoints, the salary filter and the caching setup listed under Features are implemented. The only automated test (`contextLoads`) checks that the application starts against MySQL; the endpoints themselves have no automated tests.
