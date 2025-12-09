# OSS-PROVISIONING-AGENT

Provisioning accelerator with two Spring Boot services:

- **prov-agent** (port 8080): receives service-order requests, optionally turns natural language into a TMF641-like order via Spring AI + OpenAI, logs requests with embeddings in Postgres/pgvector, and calls mock MCP backends.
- **mcp-service** (port 8081): mock MCP + fiber availability endpoints used by the agent for orchestration demos.

The stack targets Java 25, Spring Boot 3.5, PostgreSQL 16 with the pgvector extension, and Spring AI OpenAI models.

## Quick start (Docker)

```bash
docker compose up -d --build
```

Environment that matters (set via `docker-compose.yml` for prov-agent):

- `OPENAI_API_KEY` – required for the Spring AI calls (set your own key).
- `SPRING_PROFILES_ACTIVE` – defaults to `docker`.
- `SPRING_DATASOURCE_*` – Postgres connection (defaults point at the compose Postgres).

Wait for Postgres to be healthy, then exercise the APIs on:

- prov-agent: `http://localhost:8080`
- mcp-service: `http://localhost:8081`

## Local build (without Docker)

Prereqs: JDK 25, Maven 3.9+, Postgres 16 with `vector` extension enabled.

```bash
cd prov-agent
mvn -DskipTests clean package
java -jar target/prov-agent-1.0.0.jar
```

Adjust datasource in `prov-agent/src/main/resources/application.yml` or via env vars if not using Docker.

## API overview (prov-agent)

Base path: `/api/v1/service-orders`

### 1) Provision with structured JSON

- **POST** `/provision`
- Headers: `Content-Type: application/json`, optional `X-Session-Id` (UUID will be generated if absent)
- Body example:

```json
{
  "id": "SO-1001",
  "externalId": "EXT-1001",
  "orderDate": "2024-06-15T10:00:00Z",
  "state": "ACKNOWLEDGED",
  "customer": {
    "id": "CUST-001",
    "name": "Customer CUST-001"
  },
  "orderItem": [
    {
      "id": "OI-1001",
      "action": "add",
      "service": {
        "id": "SVC-1001",
        "serviceType": "FTTH",
        "serviceCharacteristic": [
          { "name": "bandwidth", "valueType": "string", "value": "1Gbps" },
          { "name": "address",   "valueType": "string", "value": "123 Fiber St" }
        ]
      }
    }
  ]
}
```

### 2) Provision from free text (uses OpenAI)

- **POST** `/provision-from-text`
- Headers: `Content-Type: text/plain`, optional `X-Session-Id`
- Body example: `Please provision 1Gbps FTTH at 123 Fiber St for customer CUST-001.`

The agent will prompt OpenAI to return a strictly valid JSON order; code fences are stripped before parsing.

## Postman examples

Create a Postman collection with two requests:

1) **Provision JSON**
   - Method/URL: `POST http://localhost:8080/api/v1/service-orders/provision`
   - Headers: `Content-Type: application/json`, `X-Session-Id: {{sessionId}}` (optional)
   - Body: raw JSON (use the structured example above).

2) **Provision From Text**
   - Method/URL: `POST http://localhost:8080/api/v1/service-orders/provision-from-text`
   - Headers: `Content-Type: text/plain`, `X-Session-Id: {{sessionId}}` (optional)
   - Body: raw text (`Please provision 1Gbps FTTH at 123 Fiber St for customer CUST-001.`).

Optional Postman variables:

```json
{
  "sessionId": "b9d2d6a4-6c73-4d7c-9c3a-123456789abc",
  "baseUrl": "http://localhost:8080"
}
```

Use `{{baseUrl}}` in request URLs if you prefer.

## Mock MCP endpoints (mcp-service)

- `POST /mcp/order/submit` – accepts JSON, returns a random `mcpOrderId`.
- `POST /mcp/service/provision` – accepts JSON, returns a random `provisioningId`.
- `POST /fiber/availability/check` – accepts JSON, returns pseudo-random availability details.

These are auto-wired into prov-agent via base URLs in `application.yml`.

## Data & migrations

- Flyway runs `V1__init_schema.sql` to create `user_request_log` with `vector(1536)` embedding column and indexes.
- Embeddings are generated via Spring AI and stored alongside request payloads and timestamps.

## Observability

- Actuator endpoints exposed: `health`, `info`, `metrics`, `prometheus` (see `management.endpoints.web.exposure.include`).

## Troubleshooting

- **OpenAI errors**: ensure `OPENAI_API_KEY` is set; adjust model names under `spring.ai.openai.*` if needed.
- **DB validation**: Postgres must have `CREATE EXTENSION vector` and match the schema created by Flyway.
- **Java version**: project defaults to Java 25; set `JAVA_HOME` accordingly or lower `<java.version>` and align toolchains if you need 21.
