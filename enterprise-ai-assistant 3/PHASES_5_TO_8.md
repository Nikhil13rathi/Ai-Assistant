# Implemented learning modules: phases 5–8

## Phase 5 — RAG document access control
`KnowledgeDocumentService` registers source text, indexes chunks as PENDING, and only re-indexes them as APPROVED after HR_ADMIN approval. `DocumentAccessPolicy` builds a vector-store metadata filter for approved documents and the user's access scope.

## Phase 6 — Business rules engine
`BusinessRulesService` applies deterministic leave validation using `LeavePolicy` configuration. The LLM is not permitted to determine eligibility.

## Phase 7 — Safe execution and approvals
The LLM tools are read-only and each checks roles in Java. Leave submission is a separate explicit API requiring `confirmed=true`; manager/HR approval is a separate endpoint. An idempotency key is scoped to the employee subject.

## Phase 8 — Audit and monitoring
`AuditService` records security-relevant lifecycle events without recording raw prompts or tokens. Micrometer counters and Actuator/Prometheus endpoints expose basic operational metrics.

## Remaining engineering work
Before production: integration tests against PostgreSQL/pgvector, Entra tenant/app registration and token claim tests, manager reporting-line checks, outbox/reconciliation for vector writes, tamper-evident audit storage, distributed tracing, PII/retention controls, rate limits, model budgets and security review.
