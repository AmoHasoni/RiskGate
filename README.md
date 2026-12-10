# RiskGate

A simulated payment gateway for high-risk merchants (e.g. gaming, crypto, travel) with rule-based risk assessment.
Every payment receives a risk score (0-100) and is set to **APPROVED**, **REVIEW** or **DECLINED**.

> ⚠️ This is a school project and is fully simulated. No real card numbers are processed or stored -
> only server-generated fake tokens (`tok_...`) and the last four digits of a card.

## Architecture

```
Browser    ─ /payments ───────► PaymentPageController ─┐
                                                       ├─► PaymentService ─► RiskEngine
API client ─ /api/payments ───► PaymentApiController ──┘        │
                                                                └─► data (in-memory → PostgreSQL later)
```

- **Controller** - HTTP, routing, form binding and choosing the response
- **Service** - business rules (risk assessment, which payments may be edited) and coordination
- **Repository** - added when the database is connected

Both controllers share the same service, so business logic and data are never duplicated.

## Tech stack

Java 21 · Spring Boot · Spring MVC · Thymeleaf · Bootstrap 5 · Bean Validation · (PostgreSQL and Docker Compose coming)

## Getting started

```bash
mvn spring-boot:run      # or run App in IntelliJ
```

## Web interface

Built with Thymeleaf and Bootstrap 5 (loaded via CDN), with no JavaScript framework.

| Page | Description |
|---|---|
| `/payments` | Dashboard with status summary and all payments |
| `/payments/{id}` | Payment details with a breakdown of the risk score |
| `/payments/new` | Form to create a payment - risk is assessed on save |
| `/payments/{id}/edit` | Edit a payment in REVIEW - risk is re-assessed on save |

Forms use a separate `PaymentForm` object with Bean Validation (`@Valid` + `BindingResult`).
Invalid input returns the form with error messages; a successful save redirects to the detail page (Post/Redirect/Get).

## REST API

| Method | URL | Response |
|---|---|---|
| GET | `/api/payments` | 200 - all payments |
| GET | `/api/payments/{id}` | 200 - one payment, or 404 |

## Risk rules

| Rule | Points |
|---|---|
| Merchant in HIGH risk category | +30 |
| Merchant in MEDIUM risk category | +15 |
| Amount above 10,000 | +25 |
| Customer outside Sweden | +15 |

| Score | Decision |
|---|---|
| 0-39 | APPROVED |
| 40-69 | REVIEW |
| 70+ | DECLINED |

Only payments in **REVIEW** (or PENDING) can be edited. Approved and declined payments are final.

## Security

- No real card data - tokenized references and last four digits only; the token is generated server-side
- All input is validated on the server; client-side checks are only for convenience
- Money is handled with `BigDecimal` to avoid rounding errors
- Secrets go in `.env` (git-ignored); `.env.example` will be added with the database setup