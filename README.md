# Dining Review App

Dining Review App is a Spring Boot REST API for submitting and moderating restaurant dining reviews, especially reviews that contain peanut, egg, and dairy allergy information.

The API uses JPA/Hibernate, stores data in an H2 database, and seeds 15 users and 15 restaurants on startup. It exposes endpoints for listing users and restaurants, retrieving records by ID or name, creating/updating dining reviews, and approving or rejecting submitted reviews.

## Technology stack

- Java 17
- Spring Boot 4.2.1
- Spring Web MVC
- Spring Data JPA / Hibernate
- H2 file database
- Lombok
- Maven Wrapper

## Architecture

```text
HTTP clients
    |
    v
REST controllers
    |
    v
application services
    |
    v
Spring Data JPA repositories
    |
    v
H2 database
```

The main packages are:

- `controllers` - REST routes and request/response mapping
- `services` - validation and business logic
- `repositories` - JPA data access
- `entities` - database models and review statuses

## Prerequisites

- Java 17 or newer
- Maven is optional; the Maven Wrapper is included
- `curl`, Postman, or another HTTP client for API testing

## Run the application

Clone the repository and start the app from its root directory:

```bash
git clone https://github.com/Ibrocold/DiningReviewApp.git
cd DiningReviewApp
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080` by default.

## Database configuration

The default configuration is in `src/main/resources/application.properties`:

| Property | Value |
|---|---|
| JDBC URL | `jdbc:h2:file:~/diner` |
| Database location | `~/diner.mv.db` |
| Username | `sa` |
| Password | `test` |
| Schema strategy | `create` |
| SQL initialization | `always` |
| H2 console | enabled |

Open the H2 console at:

```text
http://localhost:8080/h2-console
```

Use these connection settings:

```text
JDBC URL: jdbc:h2:file:~/diner
User Name: sa
Password: test
```

> **Data-reset behavior:** `spring.jpa.hibernate.ddl-auto=create` recreates the database schema on each startup, and `data.sql` re-inserts the seed users and restaurants. Changes made to application data are not persistent across restarts.

## Seed data

Startup data includes:

- 15 users with names such as `John`, `Sarah Johnson`, and `Mia Thompson`
- 15 restaurants with ZIP codes and initial allergy scores
- no preloaded dining reviews

The seed records are declared in `src/main/resources/data.sql`.

## REST API

All routes return JSON. Successful controller methods return `200 OK` unless a Spring Data save operation or framework behavior specifies otherwise. `ResponseStatusException` responses include an HTTP error status and an error message.

### Users

#### List all users

```http
GET /users
```

Example:

```bash
curl http://localhost:8080/users
```

Example response:

```json
[
  {
    "userId": 1,
    "name": "John",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "peanutInterested": true,
    "eggInterested": false,
    "dairyInterested": false
  }
]
```

#### Get a user by display name

```http
GET /users/{name}
```

Example:

```bash
curl http://localhost:8080/users/John
```

Response:

- `200 OK` with the matching user
- `400 Bad Request` if the name is blank
- `404 Not Found` if the user does not exist

Create and update user operations exist in `UserService`, but they are not currently exposed through `UserController`.

### Restaurants

#### Get a restaurant by ID

```http
GET /restaurants/{id}
```

Example:

```bash
curl http://localhost:8080/restaurants/1
```

Example response:

```json
{
  "RestaurantId": 1,
  "peanutScore": 4.8,
  "name": "The Green Fork",
  "zipCode": "10001",
  "eggScore": 4.5,
  "dairyScore": 4.7,
  "averageOverallScore": 4.67
}
```

Response:

- `200 OK` with the matching restaurant
- `404 Not Found` if the ID does not exist

#### List restaurants by ZIP code and allergy

```http
GET /restaurants?zipCode={zipCode}&allergy={allergy}
```

Example:

```bash
curl "http://localhost:8080/restaurants?zipCode=10001&allergy=dairy"
```

The route requires both query parameters. Its current implementation executes a dairy-score query regardless of the `allergy` value and returns matching restaurants with a dairy score greater than zero, ordered by dairy score from highest to lowest.

Example response:

```json
[
  {
    "RestaurantId": 1,
    "name": "The Green Fork",
    "zipCode": "10001",
    "dairyScore": 4.7
  }
]
```

This route is intended to support allergy filtering, but peanut and egg filtering are not currently selected by the `allergy` parameter.

### Dining reviews

#### Create a dining review

```http
POST /reviews
Content-Type: application/json
```

Request body:

```json
{
  "restaurantId": 1,
  "displayName": "John",
  "peanut": 5,
  "egg": 4,
  "dairy": 5,
  "commentary": "Excellent allergy-aware options.",
  "status": "PENDING"
}
```

Example:

```bash
curl -X POST http://localhost:8080/reviews \
  -H "Content-Type: application/json" \
  -d '{
    "restaurantId": 1,
    "displayName": "John",
    "peanut": 5,
    "egg": 4,
    "dairy": 5,
    "commentary": "Excellent allergy-aware options."
  }'
```

The service:

- requires the referenced display name to exist
- requires the referenced restaurant ID to exist
- validates each submitted allergy score from 1 through 5
- overrides the submitted status and stores the review as `PENDING`

Response:

- `200 OK` with the created review
- `400 Bad Request` if a user or restaurant does not exist or a score is outside 1-5

The `status` field is optional on creation because the server sets it to `PENDING`.

#### Get a review by ID

```http
GET /reviews/{id}
```

Example:

```bash
curl http://localhost:8080/reviews/1
```

Response:

- `200 OK` with the review
- `404 Not Found` if the review does not exist

#### Update a review

```http
PUT /reviews/{id}
Content-Type: application/json
```

Example:

```bash
curl -X PUT http://localhost:8080/reviews/1 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "PENDING",
    "commentary": "Updated review.",
    "peanut": 4,
    "egg": 4,
    "dairy": 5
  }'
```

The update service changes only:

- status
- commentary
- peanut score
- egg score
- dairy score

It does not change `id`, `restaurantId`, or `displayName`. It does not repeat the creation-time score range validation.

Response:

- `200 OK` with the updated review
- `404 Not Found` if the review ID does not exist

### Administrative moderation

The controller exposes an intended moderation route:

```http
PUT /admin/{id}/{adminReview}/{action}
```

Supported `action` values in the service logic are:

- `approve`
- `reject`

Approval sets the review status to `APPROVED`, recalculates the restaurant's peanut, egg, dairy, and overall averages, and saves the restaurant. Rejection sets the review status to `REJECTED`.

> **Implementation caveat:** the current `AdminController` declares `adminReview` as a `@PathVariable` entity and `action` without `@PathVariable` or `@RequestParam`. It also has an uninitialized service field rather than constructor injection. This route should be corrected before relying on it as a callable API.

## Review status

Each dining review has one of these statuses:

| Status | Meaning |
|---|---|
| `PENDING` | Submitted and awaiting moderation |
| `APPROVED` | Accepted and included in restaurant averages |
| `REJECTED` | Rejected by a moderator |

## Data models

### DiningReview

| Field | JSON type | Description |
|---|---|---|
| `Id` | number | Generated review ID |
| `restaurantId` | number | Referenced restaurant ID |
| `displayName` | string | Existing user's display name |
| `peanut` | integer | Optional peanut score from 1 to 5 |
| `egg` | integer | Optional egg score from 1 to 5 |
| `dairy` | integer | Optional dairy score from 1 to 5 |
| `commentary` | string | Review text |
| `status` | string | `PENDING`, `APPROVED`, or `REJECTED` |

### Restaurant

| Field | JSON type | Description |
|---|---|---|
| `RestaurantId` | number | Generated restaurant ID |
| `name` | string | Restaurant name |
| `zipCode` | string | Restaurant ZIP code |
| `peanutScore` | number or null | Average approved peanut score |
| `eggScore` | number or null | Average approved egg score |
| `dairyScore` | number or null | Average approved dairy score |
| `averageOverallScore` | number or null | Average across all submitted allergy-score values |

### User

| Field | JSON type | Description |
|---|---|---|
| `userId` | number | Generated user ID |
| `name` | string | Unique display name |
| `city` | string | City |
| `state` | string | State |
| `zipCode` | string | ZIP code |
| `peanutInterested` | boolean | Whether peanut allergy interest is indicated |
| `eggInterested` | boolean | Whether egg allergy interest is indicated |
| `dairyInterested` | boolean | Whether dairy allergy interest is indicated |

## Restaurant score calculation

When an approved review is moderated, the app recalculates score averages for the review's restaurant:

- peanut average: average of approved peanut values
- egg average: average of approved egg values
- dairy average: average of approved dairy values
- overall average: average across all non-null approved allergy values

Averages are rounded to two decimal places. Averages are `null` when no approved review contains the corresponding score.

## Tests

Run the test suite:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

The current test suite contains a Spring context-load smoke test.

