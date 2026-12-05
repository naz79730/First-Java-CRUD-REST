# First-Java-CRUD-REST

A REST API for managing customers (create, read, update, delete), built with Spring Boot.

- **Author:** Sudenaz Çetinkaya
- **Student ID:** 79730
- **Teammate:** Salih Efe Öztürk (79732)
- **Application name:** First-Java-CRUD-REST
- **Version:** 0.0.1-SNAPSHOT

## Technologies

- Java 21
- Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Bean Validation)
- H2 in-memory database (5 sample customers are loaded at startup from `data.sql`)
- Maven (Maven Wrapper included)
- JUnit 5 and MockMvc for tests

## How to run

Requirements: Java 21. Maven does not need to be installed, the wrapper downloads it.

```bash
# start the application on http://localhost:8080
./mvnw spring-boot:run

# run all tests
./mvnw test
```

The H2 console is available at http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:customersdb`, user: `sa`, empty password).

## Endpoints

| Method | Path | Description | Status codes |
|--------|------|-------------|--------------|
| GET | `/api/customers` | List all customers | 200 |
| GET | `/api/customers?name={text}` | Filter customers whose first or last name contains the text (case-insensitive) | 200 |
| GET | `/api/customers/{id}` | Get one customer by id | 200, 404 |
| POST | `/api/customers` | Create a new customer | 201, 400 |
| PUT | `/api/customers/{id}` | Update an existing customer | 200, 400, 404 |
| DELETE | `/api/customers/{id}` | Delete a customer | 204, 404 |
| GET | `/api/info` | Student ID, application name and version | 200 |
| GET | `/api/customers/statistics` | Total number of customers and the contributor's student ID (added by teammate via Pull Request) | 200 |

### Customer fields

| Field | Type | Rules |
|-------|------|-------|
| `id` | number | set by the database |
| `firstName` | string | required, max 50 characters |
| `lastName` | string | required, max 50 characters |
| `email` | string | required, valid email address, max 100 characters |

## Example requests and responses

### List all customers

```bash
curl -i http://localhost:8080/api/customers
```

```
HTTP/1.1 200
Content-Type: application/json

[{"id":1,"firstName":"John","lastName":"Smith","email":"john.smith@example.com"},{"id":2,"firstName":"Anna","lastName":"Kowalska","email":"anna.kowalska@example.com"},...]
```

### Get one customer

```bash
curl -i http://localhost:8080/api/customers/1
```

```
HTTP/1.1 200
Content-Type: application/json

{"id":1,"firstName":"John","lastName":"Smith","email":"john.smith@example.com"}
```

### Create a customer

```bash
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jane","lastName":"Doe","email":"jane.doe@example.com"}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/api/customers/6
Content-Type: application/json

{"id":6,"firstName":"Jane","lastName":"Doe","email":"jane.doe@example.com"}
```

### Update a customer

```bash
curl -i -X PUT http://localhost:8080/api/customers/2 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Anna","lastName":"Nowak","email":"anna.nowak@example.com"}'
```

```
HTTP/1.1 200
Content-Type: application/json

{"id":2,"firstName":"Anna","lastName":"Nowak","email":"anna.nowak@example.com"}
```

### Delete a customer

```bash
curl -i -X DELETE http://localhost:8080/api/customers/3
```

```
HTTP/1.1 204
```

### Filter by name

```bash
curl -i "http://localhost:8080/api/customers?name=John"
```

```
HTTP/1.1 200
Content-Type: application/json

[{"id":1,"firstName":"John","lastName":"Smith","email":"john.smith@example.com"},{"id":4,"firstName":"Johnny","lastName":"Walker","email":"johnny.walker@example.com"}]
```

### Statistics

```bash
curl -i http://localhost:8080/api/customers/statistics
```

```
HTTP/1.1 200
Content-Type: application/json

{"totalCustomers":5,"contributorStudentId":"79732"}
```

### Error responses

Every error is returned as JSON with the same structure.

Customer not found:

```bash
curl -i http://localhost:8080/api/customers/999
```

```
HTTP/1.1 404
Content-Type: application/json

{"timestamp":"2026-12-05T16:35:16.439371Z","status":404,"error":"Not Found","message":"Customer with id 999 not found","path":"/api/customers/999"}
```

Invalid request body (for example a wrong email address):

```bash
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jane","lastName":"Doe","email":"not-an-email"}'
```

```
HTTP/1.1 400
Content-Type: application/json

{"timestamp":"...","status":400,"error":"Bad Request","message":"Validation failed","path":"/api/customers","fieldErrors":{"email":"email must be a valid email address"}}
```

## Screenshots

| # | Test | Screenshot |
|---|------|------------|
| 1 | Application running | [01-app-running.png](doc/01-app-running.png) |
| 2 | GET all customers (200) | [02-get-all.png](doc/02-get-all.png) |
| 3 | GET customer by id (200) | [03-get-by-id.png](doc/03-get-by-id.png) |
| 4 | POST new customer (201) | [04-post.png](doc/04-post.png) |
| 5 | PUT update customer (200) | [05-put.png](doc/05-put.png) |
| 6 | DELETE customer (204) | [06-delete.png](doc/06-delete.png) |
| 7 | Filter by name (200) | [07-filter.png](doc/07-filter.png) |
| 8 | Customer not found (404) | [08-error-404.png](doc/08-error-404.png) |
| 9 | Statistics endpoint (200) | [09-statistics.png](doc/09-statistics.png) |

## Team collaboration (Pull Requests)

- **My contribution to the partner's repository:** [vistula-team-project-79732/First-Java-CRUD-REST#1](https://github.com/vistula-team-project-79732/First-Java-CRUD-REST/pull/1) - adds `GET /api/customers/statistics` with my student ID (79730).
- **Partner's contribution to this repository:** [naz79730/First-Java-CRUD-REST#2](https://github.com/naz79730/First-Java-CRUD-REST/pull/2) - adds `GET /api/customers/statistics` with his student ID (79732) and tests for it.
