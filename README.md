# Gatling + Proxy Performance Demo

A small Maven multi-module project that demonstrates a **code-first Gatling harness** against a Spring Boot proxy API.

## Modules

| Module | Purpose |
|--------|---------|
| `proxy-api` | Target REST service on port `8088` |
| `gatling-harness` | Gatling Java DSL load tests with SLO assertions |

## Proxy APIs

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/health` | Health check with order count |
| `POST` | `/api/orders` | Create order (`{"product":"...","quantity":1}`) |
| `GET` | `/api/orders/{id}` | Fetch order by id |
| `GET` | `/api/orders?limit=20` | List most recent orders (newest first) |
| `POST` | `/api/echo?delayMs=50` | Echo payload with optional artificial delay (0–5000 ms) |

Actuator health is also available at `/actuator/health`.

## Quick start

### 1. Start the proxy (terminal 1)

```bash
cd java-performance-using-gatling
chmod +x scripts/*.sh
./scripts/start-proxy.sh
```

### 2. Run smoke test (terminal 2)

```bash
./scripts/run-smoke.sh
```

### 3. Run load test

```bash
./scripts/run-load.sh
```

### 4. Open the HTML report

Each script prints the path to the latest Gatling report, for example:

```
file:///.../java-performance-using-gatling/gatling-harness/target/gatling/proxyapisimulation-.../index.html
```

Open that file in a browser.

## Simulations

| Class | Use case | Assertions |
|-------|----------|------------|
| `com.example.perf.SmokeSimulation` | 1 user, sanity check before load | 100% success |
| `com.example.perf.ProxyApiSimulation` | Default mixed REST workload (closed model) | success ≥ 99%, p95 < 500ms |
| `com.example.perf.EchoLatencySimulation` | Latency exercise via `/api/echo` only | success ≥ 99%, p95 < `p95MaxMs + echoDelayMs` |

Run a specific simulation:

```bash
./scripts/run-load.sh com.example.perf.EchoLatencySimulation
```

Load simulations use a **closed model**: a fixed number of concurrent users loop the scenario during ramp + duration.

## Tunable parameters

Prefer environment variables (scripts inject them into the Gatling JVM via `JAVA_TOOL_OPTIONS`):

| Env var | Default | Meaning |
|---------|---------|---------|
| `PERF_BASE_URL` | `http://localhost:8088` | Target base URL |
| `PERF_USERS` | `20` | Concurrent virtual users |
| `PERF_RAMP_SECONDS` | `30` | Ramp-up duration |
| `PERF_DURATION_SECONDS` | `60` | Sustained load duration |
| `PERF_SUCCESS_RATE_MIN` | `99.0` | Minimum success rate (%) |
| `PERF_P95_MAX_MS` | `500` | Maximum allowed global p95 (ms) |
| `PERF_ECHO_DELAY_MS` | `50` | Artificial echo delay for latency test |
| `PERF_SMOKE_ITERATIONS` | `10` | Smoke scenario loop count |

Example:

```bash
PERF_USERS=100 PERF_DURATION_SECONDS=120 ./scripts/run-load.sh
```

## Reading the report

The Gatling HTML report gives a clear performance picture:

1. **Global overview** — total requests, OK/KO counts, mean and percentile response times
2. **Response time distribution** — p50 / p75 / p95 / p99 over the run
3. **Requests per second** — throughput over time
4. **Active users** — concurrency profile during ramp and steady state
5. **Per-request breakdown** — request names depend on the simulation (`Create Order` / `Get Order` / `List Orders` / `Health Check` for mixed load; `Echo Request` for echo)

### Pass / fail

If an SLO fails, Gatling exits non-zero and Maven reports `BUILD FAILURE`.

## Manual Maven commands

```bash
# Build everything
mvn clean package

# Start proxy
mvn -pl proxy-api spring-boot:run

# Run default mixed-load simulation (pom pins ProxyApiSimulation)
mvn -pl gatling-harness gatling:test

# Or pick a simulation explicitly
mvn -pl gatling-harness gatling:test -Dgatling.simulationClass=com.example.perf.SmokeSimulation
```

For load tuning with bare Maven, export `PERF_*` env vars (or set `JAVA_TOOL_OPTIONS=-Dperf.users=...`) so the forked Gatling JVM sees them. Plain `mvn -Dperf.users=100` alone may not reach the Gatling process.

## Architecture

```text
gatling-harness  --HTTP-->  proxy-api:8088
     |                            |
     +-- HTML report              +-- in-memory order store
     +-- SLO assertions
```

This layout is intended as a template: add new scenarios in `ProxyScenarios.java`, wire them in a `Simulation` class, and point `PERF_BASE_URL` at any REST service.
