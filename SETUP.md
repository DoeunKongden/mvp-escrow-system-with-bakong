# Project setup guide (new developer)

This guide shows how to run `bakong-khqr-api` locally and test the REST endpoints.

## Prerequisites

- Java **25** (project uses Spring Boot `4.0.6`)
- Maven (or use the included `./mvnw`)
- PostgreSQL running locally (or via Docker)
- (Optional) A valid Bakong OpenAPI token if you want to test **transaction verification**

## 1) Configure environment variables (recommended)

Yes — **secrets and machine-specific values should come from environment variables**, not hardcoded in `application.properties`.

This project supports env-var placeholders in `src/main/resources/application.properties` (see below).

Set these env vars in your shell:

```bash
# App
export SERVER_PORT=8080
export APP_VERSION=0.0.1
export APP_API_BASE_URL="http://localhost:${SERVER_PORT}"

# Database
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/escrow_db"
export SPRING_DATASOURCE_USERNAME="postgres"
export SPRING_DATASOURCE_PASSWORD="postgres"

# Bakong (used by Bakong SDK + Bakong OpenAPI client)
export BAKONG_MERCHANT_NAME="KONGDEN DOEUN"
export BAKONG_MERCHANT_ID="035955410001"
export BAKONG_MERCHANT_CITY="Phnom Penh"
export BAKONG_ACQUIRING_BANK="KB PRASAC BANK"
export BAKONG_ESCROW_ACCOUNT_ID="doeun_kongden@pras"

# Bakong OpenAPI (needed only for /status checks that call Bakong)
export BAKONG_OPENAPI_BASE_URL="https://api-bakong.nbc.gov.kh/v1"
export BAKONG_OPENAPI_TOKEN="REPLACE_WITH_REAL_TOKEN"
```

Notes:

- `BAKONG_OPENAPI_TOKEN` is **sensitive**. Don’t commit it. If it’s empty, the app can still start, but calls that require it will fail.
- `BAKONG_*` values map to `BakongConfig` in `src/main/java/com/example/bakongkhqrapi/config/BakongConfig.java`.

## 2) Start PostgreSQL (example via Docker)

```bash
docker run --name escrow-postgres \
  -e POSTGRES_DB=escrow_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:17
```

## 3) Run the application

From the project root:

```bash
./mvnw spring-boot:run
```

App runs on:

- `http://localhost:8080` (or whatever `SERVER_PORT` is)

## 4) OpenAPI / Swagger UI

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Only endpoints under `/api/**` are included.

## 5) Test endpoints (curl examples)

### Create an escrow deposit QR

Endpoint: `POST /api/escrow/deposit`

```bash
curl -s -X POST "http://localhost:8080/api/escrow/deposit" \
  -H "Content-Type: application/json" \
  -d '{
    "buyerId": "buyer_001",
    "farmerId": "farmer_bakong_id_here",
    "amount": 0.15
  }'
```

You should receive a response like:

- `contractId`
- `qrString` (EMV string to render as QR)
- `status` (PENDING)

### Check escrow status (polling)

Endpoint: `GET /api/escrow/status/{contractId}`

```bash
curl -s "http://localhost:8080/api/escrow/status/CONTRACT_XXXXXXXX"
```

Status behavior:

- If the contract is already `FUNDED` or `RELEASED`, it returns immediately.
- If `PENDING`, it calls Bakong OpenAPI (`BakongApiClient`) to verify the MD5 payment.

### Generate farmer payout QR (admin)

Endpoint: `GET /api/admin/payout-qr/{contractId}`

```bash
curl -s "http://localhost:8080/api/admin/payout-qr/CONTRACT_XXXXXXXX"
```

This only works when the escrow contract is `FUNDED`.

### Mark contract as released (admin)

Endpoint: `POST /api/admin/mark-released/{contractId}`

```bash
curl -s -X POST "http://localhost:8080/api/admin/mark-released/CONTRACT_XXXXXXXX"
```

## Troubleshooting

- **DB connection fails**: verify Postgres is running, and `SPRING_DATASOURCE_*` env vars match it.
- **Swagger UI not found**: make sure the dependency `springdoc-openapi-starter-webmvc-ui` is present in `pom.xml` and the app started successfully.
- **Bakong verification fails**: ensure `BAKONG_OPENAPI_TOKEN` is set and valid; also check that the OpenAPI base URL is correct for your environment.

