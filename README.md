# GymFlow

## Run with Docker Compose

Docker Engine and the Docker Compose plugin are required. If `.env` is missing,
copy the example to create it.

```sh
cp .env.example .env
docker compose up --build -d
```

With the default `APP_PORT=8080`, open [GymFlow](http://localhost:8080/login)
or [Swagger UI](http://localhost:8080/swagger-ui.html). The app waits for
PostgreSQL to become ready and creates the schema on the first run. PostgreSQL
is reachable from the app through the Compose network.

Use `docker compose logs -f app` to watch startup or `docker compose down` to
stop the stack. The named volume preserves database data between runs.
The example credentials are for local development. PostgreSQL applies the
`POSTGRES_*` initialization settings when it first creates the database volume.

To run directly with Maven, use `mvn spring-boot:run`. That mode uses the
in-memory H2 database.
