# JDBC Connection Pooling Toggle (Java)

This project demonstrates concurrent database query execution in Java, with a simple switch to compare:

- **Connection pooling ON** (via `HikariDataSource`)
- **Connection pooling OFF** (new JDBC connection per query)

The main file is:

- `src/JavaPoolingToggle.java`

## What this program does

1. Creates a fixed thread pool.
2. Submits concurrent query tasks.
3. Runs `SELECT SYSDATE FROM dual` repeatedly.
4. Prints per-query thread output like `T3-Q12: <value>`.
5. Prints total elapsed time at the end.

## Prerequisites

- Java (JDK 11+ recommended)
- Oracle JDBC driver available in your classpath
- Oracle database reachable from your machine

## Configuration

Set these values in a local `.env` file (project root) or as OS environment variables:

```env
DB_URL=jdbc:oracle:thin:@//YOUR_HOST:1521/xe
DB_USER=your_username
DB_PASSWORD=your_password
```

## Toggle pooled vs non-pooled mode

In `JavaPoolingToggle.java`:

```java
private static final boolean USE_CONNECTION_POOLING = true;
```

- `true`  -> uses pooled connections
- `false` -> uses `DriverManager.getConnection(...)` for each query

## Workload tuning

You can change:

- `numThreads` (currently `10`)
- `queriesPerThread` (currently `50`)

Total queries executed:

```text
numThreads * queriesPerThread
```

## Run from IntelliJ IDEA

1. Open project.
2. Ensure Oracle JDBC library is configured in project/module dependencies.
3. Set environment variables (or keep `.env` in project root).
4. Run `JavaPoolingToggle`.

## Notes

- Credentials should never be hardcoded in source files.
- Do not commit `.env` to GitHub.
- `out/` and IDE-generated files are build/editor artifacts and should not be committed.
