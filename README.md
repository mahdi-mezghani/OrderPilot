# OrderPilot

OrderPilot is an academic, service-oriented desktop MVP for small Tunisian online merchants. It brings product, customer, order, stock, shipment, and usage-record management into one Java application.

The illustrative usage rate is **0.500 TND per confirmed order**. It is a configurable development assumption, not a validated commercial price, invoice, payment, or settlement.

## Features

- Product and customer CRUD, including active/deactivated records.
- Pending order creation and editing.
- Server-calculated totals and unit-price snapshots.
- Stock-aware order confirmation and cancellation stock restoration.
- Order lifecycle and status history.
- Shipment booking and status refresh through a SOAP simulator.
- Illustrative usage-event and charge summaries.
- JavaFX desktop interface consuming the REST API.
- XML, XSD, and namespace-aware XPath demonstration.

## Technology and architecture

- Java 17-compatible source and Maven build.
- JavaFX desktop client.
- Jersey/JAX-RS REST resources on Grizzly at `http://localhost:8080`.
- JPA/Hibernate business and persistence layer.
- Persistent H2 development database or optional PostgreSQL.
- Jakarta XML Web Services SOAP delivery simulator at `http://localhost:8081/ws/shipping?wsdl`.
- Generated JAX-WS client proxy, WSDL, JAXB/JAXP/XSD/XPath, and JUnit 5.

```mermaid
flowchart LR
  FX[JavaFX client] -->|HTTP/JSON| REST[Jersey REST API]
  REST --> SERVICES[Service and business rules]
  SERVICES -->|JPA/Hibernate| DB[(H2 or PostgreSQL)]
  SERVICES -->|Generated JAX-WS proxy from WSDL| SOAP[In-memory shipping simulator]
```

The JavaFX client does not connect directly to the database or SOAP. REST resources delegate merchant operations and business rules to services. A database transaction covers local JPA changes; it does not include the remote SOAP call.

## Prerequisites and build

- JDK 17 or newer. Maven compiles with `--release 17`.
- Maven 3.9 or newer.
- PostgreSQL 12+ for PostgreSQL-backed runs (optional for the local H2 development mode).

```powershell
cd C:\Users\DELL\Desktop\OrderPilot
mvn clean verify
```

The test suite uses a dedicated in-memory H2 database and does not connect to a configured merchant database.

## Database

Without database environment variables, REST uses a persistent local development database at `data/orderpilot.mv.db`. Hibernate schema update is used; startup does not drop the database.

To use PostgreSQL, create a database/user as described in [database setup](docs/database-setup.md), then set these variables in the terminal that launches REST:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/orderpilot"
$env:DB_USERNAME="orderpilot"
$env:DB_PASSWORD="your-local-password"
```

`.env.example` contains placeholders only. The app does not load `.env` automatically.

## Database creation script and sample data

- PostgreSQL schema reference: `src/main/resources/sql/schema.sql`
- Representative sample product data: `src/main/resources/sql/sample-data.sql`
- Setup instructions: [docs/database-setup.md](docs/database-setup.md)

The SQL script creates the product, customer, order, order-item, shipment, usage-event, and status-history tables and their constraints. It is intended for PostgreSQL. The default H2 development database is configured by `DatabaseConfig`; Hibernate uses `schema update` and does not execute `schema.sql` automatically.

Use only fictional data for demonstrations. The included sample data contains only a sample product.

## Launch the three applications

Start each command in its own VS Code terminal from the project directory. Start SOAP before using delivery actions.

```powershell
mvn -q exec:java "-Dexec.mainClass=com.orderpilot.soap.SoapServer"
```

```powershell
mvn -q exec:java "-Dexec.mainClass=com.orderpilot.rest.RestServer"
```

```powershell
mvn -q javafx:run
```

Alternatively, use `scripts\run-soap-server.bat`, `scripts\run-rest-server.bat`, and `scripts\run-client.bat`. If port 8080 is already occupied, stop or reconfigure the specific process using it.

## JavaFX workflow

The client provides dashboard metrics, product/customer create-edit-deactivate forms, pending order create/edit/delete actions, order confirmation/preparation/cancellation/history, shipment booking/status refresh, and usage event/summary views. Orders accept multiple item lines in the form `productId:quantity, productId:quantity`; IDs are visible in the product and customer tables.

The dashboard and all section refresh buttons use the REST API and show service/API errors in a dialog. No screen connects directly to the database or SOAP endpoint.

## REST endpoints

Base URL: `http://localhost:8080/api`

| Method | Path | Purpose |
|---|---|---|
| POST, GET | `/products` | Create/list active products |
| GET, PUT, DELETE | `/products/{id}` | Read/update/deactivate product |
| POST, GET | `/customers` | Create/list active customers |
| GET, PUT, DELETE | `/customers/{id}` | Read/update/deactivate customer |
| POST, GET | `/orders` | Create/list orders |
| GET, PUT, DELETE | `/orders/{id}` | Read/update pending/soft-delete pending order |
| POST | `/orders/{id}/confirm` | Confirm, deduct stock, record usage |
| POST | `/orders/{id}/prepare` | Start preparation |
| POST | `/orders/{id}/cancel` | Cancel eligible order and restore stock |
| POST | `/orders/{id}/ship` | Book shipment through SOAP |
| GET | `/orders/{id}/history` | Read status history |
| GET | `/shipments`, `/shipments/{id}` | List/read shipments |
| POST | `/shipments/{id}/refresh-status` | Fetch partner status |
| GET | `/usage`, `/usage/summary` | Read usage events and illustrative totals |

Expected business errors return JSON shaped as `{ "error": "...", "status": 409, "timestamp": "..." }`. Creates return 201; deletes return 204.

The Postman collection is [here](docs/orderpilot-postman.json).

## SOAP and WSDL client generation

Start SOAP before REST. The WSDL is `http://localhost:8081/ws/shipping?wsdl`. A copy of the published WSDL is in `src/main/resources/wsdl/shipping.wsdl`; generated JAX-WS client source is checked in under `com.orderpilot.soap.generated`. The REST backend uses this generated service/port, not a direct method call.

To regenerate proxy source from the currently published WSDL, start SOAP and run:

```powershell
mvn clean "-Psoap-proxy-generation" generate-sources
```

SoapUI can create a project directly from the WSDL. See [SoapUI steps](docs/soapui-testing.md). The simulator keeps shipment state in memory and resets it on restart; status reads progress deterministically from BOOKED to IN_TRANSIT to DELIVERED.

## XML, XSD, XPath

`src/main/resources/xml/shipment-manifest.xml` is a valid sample, and `shipment-manifest-invalid.xml` intentionally violates the schema. `ManifestXml` validates using JAXP and evaluates namespaced XPath queries with the `op` prefix.

```powershell
mvn -q exec:java "-Dexec.mainClass=com.orderpilot.xml.ManifestXml"
```

## Testing

```powershell
mvn clean verify
```

To additionally exercise the generated proxy against a live SOAP server:

```powershell
mvn "-Dorderpilot.soap.integration=true" "-Dtest=ShippingPartnerProxyIntegrationTest" test
```

The Maven verification suite contains focused unit/workflow/XML tests. The opt-in live SOAP integration test is skipped by default. The most recent independent verification found 14 passed, 0 failures, 0 errors, and 1 skipped test; the separate SOAP proxy integration test passed.

An isolated REST-to-SOAP workflow was also exercised with temporary in-memory H2. It did not prove the database mode of the currently running REST process or concurrent stock safety.

## Known limitations

- No authentication or multi-merchant isolation.
- SOAP simulator is in-memory and demonstration-only.
- This is an academic MVP, not a production billing/payment system.
- Usage records are illustrative; the entity is not strictly immutable at the ORM level.
- Sequential duplicate confirmation was tested, but concurrent stock safety is not established.
- JavaFX startup and the complete GUI workflow require manual rehearsal.
- No comprehensive automated JavaFX UI test suite exists.
- PostgreSQL credentials and server lifecycle remain local setup responsibilities.
