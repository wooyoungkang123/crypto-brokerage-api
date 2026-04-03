# Crypto Trading & Transfer Platform

![Java 21](https://img.shields.io/badge/Java-21-blue?logo=openjdk)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-purple?logo=kotlin)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?logo=postgresql)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

A production-style backend for simulated crypto brokerage operations — buy/sell orders, wallet transfers, a double-entry ledger, and a compliance engine. Built with Kotlin, Spring Boot 3, and PostgreSQL to demonstrate real financial infrastructure patterns.

> **Built for**: SoFi Crypto Engineering internship — matching the team's core product (digital asset trading, transfers, compliance, and scalability).

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Quick Start](#quick-start)
- [API Reference](#api-reference)
- [Database Schema](#database-schema)
- [Design Decisions](#design-decisions)
- [Running Tests](#running-tests)
- [Error Codes](#error-codes)

---

## Features

| Feature | Details |
|---------|---------|
| **User registration & KYC** | PENDING → VERIFIED → REJECTED; only VERIFIED users can trade or transfer |
| **Multi-asset wallets** | BTC, ETH, USDC wallets auto-provisioned on signup |
| **Double-entry ledger** | Every balance change is an immutable ledger row; `SELECT FOR UPDATE` prevents race conditions |
| **Buy / Sell orders** | Instant fill at mock price; atomic USDC ↔ crypto swap in a single transaction |
| **Crypto transfers** | Internal wallet-to-wallet with BTC/ETH address format validation |
| **Velocity limiting** | $10,000 USD rolling 24-hour cap per user |
| **Large-transfer flagging** | Transfers ≥ $3,000 flagged and logged; execution still completes |
| **Blocklist** | Configurable bad-actor address list; blocked transfers are rejected and logged |
| **Idempotency** | `Idempotency-Key` header on all POST endpoints — safe to retry without double-execution |
| **Audit log** | Immutable append-only log for every trade, transfer, and state change |
| **Mock price feed** | BTC ~$65k, ETH ~$3.2k, USDC $1 — with ±2% randomized drift every 30s |

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         REST Layer                               │
│   /users   /wallets   /orders   /transfers   /compliance        │
│   /prices                                                        │
│                 [Idempotency-Key interceptor]                    │
└─────────────────────────┬───────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────┐
│                       Service Layer                              │
│   UserService    WalletService    LedgerService                  │
│   OrderService   TransferService  PriceFeedService               │
│   AuditLogService                                                 │
└──────────┬──────────────────────────────┬───────────────────────┘
           │                              │
┌──────────▼──────────┐   ┌──────────────▼────────────────────────┐
│   Compliance Engine │   │          Repository Layer              │
│                     │   │   Spring Data JPA + native JDBC        │
│   VelocityChecker   │   │   (SELECT FOR UPDATE on ledger balance │
│   BlocklistChecker  │   │    and velocity window queries)        │
│   FlaggingRule      │   └──────────────┬────────────────────────┘
└─────────────────────┘                  │
                            ┌────────────▼──────────────┐
                            │        PostgreSQL          │
                            │  users                     │
                            │  wallets                   │
                            │  ledger_entries            │
                            │  orders                    │
                            │  transfers                 │
                            │  compliance_events         │
                            │  audit_log  (immutable)    │
                            │  idempotency_keys          │
                            │  blocklist                 │
                            └───────────────────────────┘
```

### Compliance Pipeline (transfer path)

```
Request → Address validation → Blocklist check → Velocity check → Flagging check → Ledger debit/credit
              ↓ fail                ↓ fail              ↓ fail            ↓ flag
          INVALID_ADDRESS      BLOCKLIST_HIT    VELOCITY_EXCEEDED    status=FLAGGED
```

---

## Quick Start

**Requirements**: JDK 17+, Docker

### Option 1 — Docker Compose (recommended)

```bash
git clone https://github.com/your-username/sofi-crypto.git
cd sofi-crypto
docker-compose up
```

App runs at `http://localhost:8080`. Postgres starts with health checks before the app connects.

### Option 2 — Run locally

```bash
# Start Postgres
docker run -d \
  --name sofi-postgres \
  -e POSTGRES_DB=sofi_crypto \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15-alpine

# Run the app (Flyway migrations apply automatically)
./gradlew bootRun
```

---

## API Reference

All endpoints are prefixed with `/api/v1`.  
POST endpoints accept an optional `Idempotency-Key` header.

### Users

```bash
# Register
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","name":"Alice","password":"securepass123"}'
# → 201 { id, email, name, kycStatus: "PENDING", createdAt }

# Get user
curl http://localhost:8080/api/v1/users/{id}

# Approve KYC (admin)
curl -X PATCH http://localhost:8080/api/v1/users/{id}/kyc \
  -H "Content-Type: application/json" \
  -d '{"status":"VERIFIED"}'
```

### Wallets

```bash
# List wallets with live balances (BTC, ETH, USDC)
curl http://localhost:8080/api/v1/users/{userId}/wallets
# → [{ id, asset, address, balance }, ...]
```

### Orders

```bash
# Buy 0.1 BTC  (requires VERIFIED KYC and sufficient USDC balance)
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: buy-btc-001" \
  -d '{"userId":"{id}","asset":"BTC","side":"BUY","quantity":"0.1"}'
# → 201 { id, asset, side, quantity, priceUsd, totalUsd, status:"FILLED", filledAt }

# Sell 1 ETH
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":"{id}","asset":"ETH","side":"SELL","quantity":"1"}'

# Order status
curl http://localhost:8080/api/v1/orders/{orderId}

# Order history
curl http://localhost:8080/api/v1/users/{userId}/orders
```

### Transfers

```bash
# Transfer 0.5 ETH to another wallet
curl -X POST http://localhost:8080/api/v1/transfers \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: xfer-eth-001" \
  -d '{
    "senderUserId": "{id}",
    "destinationAddress": "0xabc123def456abc123def456abc123def456abc1",
    "asset": "ETH",
    "amount": "0.5"
  }'
# → 201 { id, asset, amount, status:"COMPLETED"|"FLAGGED", ... }

curl http://localhost:8080/api/v1/transfers/{id}
```

### Compliance & Prices

```bash
# All compliance events  (admin view)
curl http://localhost:8080/api/v1/compliance/events

# Live mock prices
curl http://localhost:8080/api/v1/prices
# → { "BTC": 65234.12, "ETH": 3187.50, "USDC": 1.00 }
```

---

## Database Schema

```
users              id · email · name · password_hash · kyc_status · created_at
wallets            id · user_id → users · asset · address  (unique per user+asset)
ledger_entries     id · wallet_id → wallets · amount · balance_after · entry_type · reference_id
orders             id · user_id → users · asset · side · quantity · price_usd · total_usd · status
transfers          id · sender_wallet_id · receiver_wallet_id · asset · amount · status
compliance_events  id · user_id → users · event_type · reference_id · details (jsonb)
audit_log          id · entity_type · entity_id · action · actor_id · payload (jsonb)   [immutable]
idempotency_keys   key (pk) · response_body (jsonb) · status_code
blocklist          address (pk) · created_at
```

Schema is managed via [Flyway](https://flywaydb.org/) — versioned migrations in [`src/main/resources/db/migration/`](src/main/resources/db/migration/).

---

## Design Decisions

**Double-entry ledger over mutable balance column**  
Every balance change appends an immutable `ledger_entry` row. The current balance is the `balance_after` of the most recent entry for a wallet — never a column that gets overwritten. This gives a full, auditable history of every credit and debit, and makes it impossible for a silent update to corrupt a balance without leaving a trace.

**SELECT FOR UPDATE on balance reads**  
Before debiting, `LedgerService` locks the wallet row in the database. This prevents the classic race condition where two concurrent requests both read the same stale balance, both pass the sufficiency check, and together overdraw the account.

**Compliance pipeline with fail-fast ordering**  
Checks run in strict order: address format → blocklist → velocity → flagging. A blocklist hit short-circuits before ever touching the velocity checker. This keeps the pipeline cheap for the common case and avoids unnecessary compliance event writes on invalid requests.

**Idempotency at the infrastructure layer**  
The `IdempotencyInterceptor` wraps all POST handlers. On first call it stores the response body and status code in `idempotency_keys`. On replay it returns the cached response without re-entering any service code — so retrying a failed network call never double-charges a user.

**Sealed class error hierarchy**  
All domain errors extend a sealed `DomainException` with a machine-readable `code` field. The `GlobalExceptionHandler` maps each subtype to the correct HTTP status. Callers can pattern-match on `code` without parsing error messages.

---

## Running Tests

```bash
./gradlew test
```

Test coverage includes:

| Test file | What it covers |
|-----------|---------------|
| `VelocityCheckerTest` | Under-limit pass, over-limit throws + logs event, edge case at exact limit |
| `ComplianceServiceTest` | Invalid address rejection, blocklist propagation, flagging return value |
| `LedgerServiceTest` | Successful debit, insufficient funds, credit balance math, zero balance |
| `OrderServiceTest` | Buy (USDC debit + BTC credit), sell (reverse), KYC gate |
| `TransferServiceTest` | Happy path, blocklist rejection without ledger touch, flagged transfer still executes |

---

## Error Codes

All error responses:
```json
{
  "code": "INSUFFICIENT_FUNDS",
  "message": "Insufficient USDC balance",
  "timestamp": "2025-01-15T10:30:00Z"
}
```

| Code | HTTP | Trigger |
|------|------|---------|
| `KYC_NOT_VERIFIED` | 422 | Trading or transfer attempted before KYC approval |
| `INSUFFICIENT_FUNDS` | 422 | Wallet balance below required amount |
| `VELOCITY_LIMIT_EXCEEDED` | 422 | 24-hour $10,000 rolling limit reached |
| `BLOCKLIST_HIT` | 422 | Destination address is on the blocklist |
| `INVALID_ADDRESS` | 422 | Address format invalid for the asset type |
| `UNSUPPORTED_ASSET` | 422 | Asset not in BTC / ETH / USDC |
| `DUPLICATE_EMAIL` | 409 | Email already registered |
| `USER_NOT_FOUND` | 404 | User ID does not exist |
| `WALLET_NOT_FOUND` | 404 | Wallet not found by ID or address |
| `ORDER_NOT_FOUND` | 404 | Order ID does not exist |
| `TRANSFER_NOT_FOUND` | 404 | Transfer ID does not exist |
| `VALIDATION_ERROR` | 400 | Request body failed field validation |

---

## License

[MIT](LICENSE)
