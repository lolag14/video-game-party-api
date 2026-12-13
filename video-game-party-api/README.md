# Video Game Party API

Advanced Server Programming, Fall 2026 final project. A REST API for video-game
parties, built with Spring Boot 4, Java 21, Spring Data JPA, MySQL, and JWT.

## Contents

- [Quick start](#quick-start)
- [Run](#run)
- [Database](#database)
- [Entities](#entities)
- [REST API](#rest-api)
- [Rules](#rules)
- [Errors](#errors)
- [Authentication](#authentication)
- [Docker](#docker)
- [Client](#client)
- [Demo script](#demo-script)

## Quick start

Open Docker Desktop first. Run all commands from the repository root
(the folder that contains `client` and `reset.sql`).

Terminal 1, start with fresh demo data:

```shell
docker compose -f video-game-party-api/docker-compose.yml down -v
docker compose -f video-game-party-api/docker-compose.yml up --build
```

Terminal 2, serve the client:

```shell
python -m http.server 5500 --directory client
```

Open <http://localhost:5500> and log in as `mina` / `mina1234`.

To stop, press Ctrl+C in both terminals, then run:

```shell
docker compose -f video-game-party-api/docker-compose.yml down -v
```

## Run

Requires JDK 21 and MySQL 8, or use [Docker](#docker). From this directory:

```shell
# Windows
.\gradlew.bat bootRun

# macOS/Linux
./gradlew bootRun
```

The API listens on <http://localhost:8080>. Swagger UI is at
<http://localhost:8080/swagger-ui.html>.

Run the tests with `.\gradlew.bat test` on Windows or `./gradlew test` on
macOS/Linux. Integration tests use the database seeded by `reset.sql`.

## Database

For a local MySQL installation, create the database and application user once
as a MySQL administrator:

```sql
CREATE DATABASE gamepartydb CHARACTER SET utf8mb4;
CREATE USER 'partyapp'@'localhost' IDENTIFIED BY 'replace-with-a-local-password';
GRANT ALL PRIVILEGES ON gamepartydb.* TO 'partyapp'@'localhost';
```

From the repository root, load the schema and demo data:

```shell
mysql -u root -p < reset.sql
```

`reset.sql` drops and recreates the `game`, `app_user`, and `party` tables and
restores the starting data. Hibernate uses `ddl-auto=validate`: it checks the
schema but does not create it. Set `DB_PASSWORD` to the local password you
chose for `partyapp`.

The application defaults to `jdbc:mysql://localhost:3306/gamepartydb` with
user `partyapp`. Override the connection with `DB_URL`, `DB_USER`, and
`DB_PASSWORD`. Set `JWT_SECRET` to a strong private value outside local
development; never use the development default in a deployed environment.

## Entities

| Entity | Field | Type | Meaning and constraints |
|---|---|---|---|
| Game | `id` | Long | Server-assigned primary key |
| Game | `name` | String | Required, not blank; at most 100 characters |
| Game | `genre` | String | Required, not blank; at most 50 characters |
| Game | `minPlayers` | int | Minimum party size; at least 1 |
| Game | `maxPlayers` | int | Maximum party size; at least `minPlayers` |
| Game | `releaseYear` | int | Year the game was released |
| Party | `id` | Long | Server-assigned primary key |
| Party | `game` | Game | Many parties belong to one game |
| Party | `owner` | AppUser | Many parties belong to one account; set from login |
| Party | `createdAt` | LocalDateTime | Set by the server |
| Party | `name` | String | Required, not blank; at most 100 characters |
| Party | `startTime` | LocalDateTime | Must be within the next 30 days |
| Party | `partySize` | int | At least 1 and within the game's player range |

The starting games are:

| ID | Name | Genre | Players |
|---|---|---|---|
| 1 | Overcooked 2 | co-op | 1-4 |
| 2 | Portal 2 | co-op | 2-2 |
| 3 | Among Us | party | 4-10 |
| 4 | Rocket League | sports | 2-4 |

## REST API

| Code | Method | Path | Who may call it | Status | Description |
|---|---|---|---|---|---|
| A1 | POST | `/api/auth/signup` | Anyone | 201, 400, 409 | Creates a USER account |
| A2 | POST | `/api/auth/login` | Anyone | 200, 400, 401 | Returns a JWT access token |
| P1 | POST | `/api/games` | Admin | 201, 400, 401, 403 | Creates a game |
| P2 | GET | `/api/games?players=` | Anyone | 200, 400 | Lists games, optionally filtered by player count |
| P3 | GET | `/api/games/{id}` | Anyone | 200, 404 | Finds a game |
| P4 | PUT | `/api/games/{id}` | Admin | 200, 400, 401, 403, 404, 409 | Replaces a game |
| P5 | DELETE | `/api/games/{id}` | Admin | 204, 401, 403, 404, 409 | Deletes a game |
| C1 | POST | `/api/games/{gameId}/parties` | Logged in; becomes owner | 201, 400, 401, 404, 409 | Creates a party for a game |
| C2 | GET | `/api/games/{gameId}/parties` | Anyone | 200, 404 | Lists a game's parties by start time |
| C3 | GET | `/api/parties/mine` | Logged in | 200, 401 | Lists the caller's parties by start time |
| C4 | GET | `/api/parties/{id}` | Owner or admin | 200, 401, 403, 404 | Finds a party |
| C5 | PUT | `/api/parties/{id}` | Owner only | 200, 400, 401, 403, 404, 409 | Updates a party's name, start time, and size |
| C6 | DELETE | `/api/parties/{id}` | Owner or admin | 204, 401, 403, 404 | Cancels a party |

`GET /api/games?players=n` returns games for which
`minPlayers <= n <= maxPlayers`. Without the filter it returns all games. A
value that is not a whole number of at least 1 returns 400.

## Rules

| Rule | What it checks | Endpoints | Status | Example message |
|---|---|---|---|---|
| A | The same player does not already have another party for this game at this start time | Create or update party | 409 | `you already have a party for game 4 at that time` |
| B | Start time is within the next 30 days and party size is within the game's player range | Create or update party | 400 | `startTime must be within the next 30 days`; `partySize 6 must be between 2 and 4 for game 4` |

For party creation and updates, request validation runs first, followed by
resource lookup (404), ownership authorization on updates (403), Rule B, and
then Rule A. An update's Rule A check ignores the party being edited. Rule B
is rechecked on every update, so a party whose start time is now in the past
cannot be edited until given a valid start time.

Updating a game's player range returns 409 with
`game 3 has a party outside the new range` if existing parties would fall
outside the new range. Deleting a game that still has parties returns 409
with `game 4 has parties`.

## Errors

Error responses use a consistent `ErrorBody`:

| Field | Meaning |
|---|---|
| `status` | HTTP status code |
| `error` | HTTP reason phrase |
| `message` | Description of the error |
| `path` | Requested URL path |
| `fieldErrors` | Invalid fields and their messages; empty when not applicable |

Common statuses include 400 for invalid input, 401 for missing or invalid
credentials, 403 for insufficient permission, 404 for a missing resource,
409 for a conflict with existing data, and 500 for an unexpected server
error. Unexpected server errors return `unexpected server error`; details are
written to the server log.

## Authentication

Reading games and a game's parties is public. Signup and login are public too.
The C3 party list and the remaining endpoints require authentication. Only
admins may create, replace, or delete games. A party can be read or cancelled
by its owner or an admin; only its owner can update it.

Log in at `POST /api/auth/login`, for example with
`{ "username": "mina", "password": "mina1234" }`. The response contains a
signed `accessToken` valid for 30 minutes. Send it as
`Authorization: Bearer <accessToken>`. HTTP Basic authentication is also
supported.

Demo accounts (for local class use only):

| Username | Password | Role |
|---|---|---|
| mina | mina1234 | USER |
| omar | omar1234 | USER |
| admin | admin1234 | ADMIN |

Signup always creates a `USER`. A new party's owner comes from the
authenticated account, not the request body. Passwords are stored as BCrypt
hashes.

## Docker

From this directory, start MySQL and the API together:

```shell
docker compose up --build
```

On the first database initialization, Compose mounts `../reset.sql` into the
MySQL initialization directory and loads the demo schema and data. The
database is published on host port 3307 and the API on port 8080. To restore
the starting data later:

```shell
docker compose exec -T db sh -c 'mysql -uroot -proot < /docker-entrypoint-initdb.d/reset.sql'
```

The Compose credentials and JWT defaults are for local development only.
Use private secrets and suitable database credentials for any deployment.

To serve the browser demo, run this from the repository root:

```shell
python -m http.server 5500 --directory client
```

Then open <http://localhost:5500>. The API's CORS allowlist already includes
`http://localhost:5500` and `http://127.0.0.1:5500`.

To stop, press Ctrl+C in the client and Compose terminals. Then, from this
directory, remove the containers and database data:

```shell
docker compose down -v
```

## Client

The browser demo is a single HTML page with JavaScript `fetch` calls to the
API. It supports account signup and login, browsing and filtering games,
viewing a game's parties, creating a party, and viewing and cancelling the
logged-in user's own parties. It runs at <http://localhost:5500>.

## Demo script

Start with the seeded database. Log in using the browser client or the API,
then try:

1. As `mina`, call `GET /api/parties/mine` and note the start time of her
   Rocket League party.
2. As `mina`, create another Rocket League party with that same start time;
   expect 409 (Rule A).
3. As `mina`, try a Rocket League party of 6, or a start time 60 days ahead;
   each should return 400 (Rule B).
4. As `omar`, request `GET /api/parties/1`, Mina's party; expect 403.
5. As `admin`, call `DELETE /api/games/4`; expect 409 because it has parties.
6. As `admin`, replace game 3 with `maxPlayers` set to 5; expect 409 because
   Among Us parties have sizes 8 and 6.

AI notice: Since the project scale is quite large it was hard to get started, so I used AI to plan out the steps in which I should execute the project. Anywhere I got stuck I asked Claude how to proceed. I also used it to generate http tests and table sections of the README.