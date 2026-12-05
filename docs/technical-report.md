# OrderPilot Technical Report

OrderPilot is a Java 17-compatible academic MVP that centralizes product, customer, order, stock, delivery, and usage-charge workflows for one Tunisian merchant workspace. JavaFX communicates only with Jersey REST endpoints; the REST layer uses JPA/Hibernate and PostgreSQL when configured. Persistent local H2 is the no-configuration development fallback.

The order service calculates totals from product-price snapshots. Confirmation checks active products and available inventory, deducts stock, records one immutable usage event at the current illustrative rate, and writes status history in one transaction. Cancellation of confirmed/preparing orders restores stock without removing billing history. Shipment booking goes through the generated JAX-WS proxy created from the published WSDL; only after acceptance does the REST service store recipient snapshots and transition the order.

## Verification report

| Component | Test performed | Result | Evidence or limitation |
|---|---|---|---|
| Maven | `mvn clean verify` | PASSED | Java sources compile with `--release 17`; 15 tests discovered, 14 passed and the opt-in live SOAP test was skipped by default. |
| JUnit | Unit and workflow tests | PASSED | Isolated in-memory H2; product/customer validation, totals, duplicate confirmation, stock deduction/restoration, history, status transitions, usage, XSD and XPath. |
| PostgreSQL | CRUD, schema, transaction and order-shipping flow | PASSED | Ran on a temporary isolated PostgreSQL 18 cluster/database; did not alter the installed PostgreSQL service or any existing database. |
| SOAP | Server startup, WSDL, booking and status retrieval | PASSED | WSDL returned HTTP 200; live generated-proxy JUnit test passed. |
| SOAP client | WSDL-generated proxy source and REST integration | PASSED | `wsimport` generated checked-in source; REST workflow booked shipment and persisted partner tracking reference. |
| REST | Product/customer/order/usage/shipment requests and validation | PASSED | Live PostgreSQL-backed HTTP checks covered every declared endpoint, CRUD/soft-delete behavior, invalid/missing inputs, transitions, duplicate and insufficient-stock handling, shipment refresh, and usage/history. |
| Business logic | Confirm, prepare, ship, refresh, duplicate prevention, cancellation | PASSED | H2 runtime and isolated PostgreSQL workflow; stock/usage/history outcomes checked. |
| JavaFX | Application startup and GUI flow | NOT TESTED | Debug launcher reported startup, but the process/window was no longer present when checked. No GUI interaction result is claimed. |
| XML | Valid/invalid XSD and XPath | PASSED | Automated JUnit checks validate the valid manifest, reject invalid manifest, and extract city through the namespace context. |

The installed PostgreSQL service did not provide credentials, so it was not used. Instead, PostgreSQL integration tests used a disposable local cluster initialized specifically for this test and a separate `orderpilot_it` database.

## Remaining limitations

- The SOAP simulator stores shipments in memory and loses them at restart.
- The final build ran on JDK 25 with `--release 17`; an actual JDK 17 runtime was not available for verification.
- Authentication and multi-merchant isolation are outside the academic MVP.
- The usage amount is illustrative, and no payments are processed.
- JavaFX is a functional MVP interface; automated GUI interaction was not available.
