# Fraud-check BLOCKED test: investigation notes

## Context

- Project branch: `mocks`.
- Tested image: `nobugsme/nbank:with_fraud_check`.
- Test: `transferWithFraudCheckWithBlockedDecisionTest`.
- WireMock response: HTTP 200 with `status=SUCCESS` and `decision=BLOCKED`.

## Observed behavior

The transfer endpoint returns HTTP 500 for the BLOCKED decision. The app logs confirm that it received the Fraud response with `decision=BLOCKED`. It then tries to persist a transaction with status `BLOCKED`.

PostgreSQL rejects the write with `DataIntegrityViolationException`: the `transactions_status_check` constraint permits only `PENDING`, `COMPLETED`, `ON_HOLD`, and `FAILED`, not `BLOCKED`. The API returns the resulting internal error instead of a normal blocked-transfer response.

## Schema and migration evidence

The database was at Flyway schema version 3. On startup, the app image applied V4 (`Add transaction status and fraud check`) and V5. The active schema then contained the constraint listed above. The Postgres data directory is a persistent Docker volume, but the current app image did run the migrations against it; the test failure is not caused by the WireMock response or an invalid test amount.

## Testing conclusion

The acceptance scenario expects a blocked transfer, not HTTP 500. Keep the test expectation aligned with that behavior; do not make 500 the expected result. The backend/schema needs a fix, such as allowing or mapping the blocked transaction status, followed by a corrected application image/migration. Recreating only the Postgres container would not fix this, and recreating the database would rerun the same migration unless it is corrected.

The test was run and reproduced the failure. It created two users and cleanup deleted them afterward.
