# Changelog

## 0.1.0 (unreleased)
- Fail fast on out-of-range configuration (`sampling-rate`, `capture.max-body-size`, async queue/worker/batch); remove silent clamps
- `@Audit`, `@AuditIgnore`, `@EnableControllerAudit`
- Request/response capture: timestamps, duration, headers, bodies, handler, client IP, user, correlation id, error
- Sync and async (bounded queue, batched) writing with DROP / BLOCK / CALLER_RUNS overflow policies
- JDBC sink (app or separate DataSource, optional table auto-creation)
- Optional Kafka sink (`controller-audit-kafka`)
- Header and JSON/form field masking, body size limit, path exclusion, sampling
- Query-string and exception-message masking (optional `controller-audit.mask.query-fields`)
