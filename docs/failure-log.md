# Failure log

Use one row per failure. Reproduce the problem and compare it to SRS v2.2 before opening a defect.
Remove credentials, tokens and personal information from evidence.

| Date | Owner | Test ID | Expected | Observed | Cause (app/test/data/environment/unknown) | Bug ID | Status or PR |
|---|---|---|---|---|---|---|---|
| 2027-01-01 | Member 6 (Tharani) | API-M6-011 | After purchasing 3 of 10 units via `POST /api/client/purchases`, `availableStock` becomes `7` (SRS 7.5) | Purchase returns `201` and creates Admin sale, but `availableStock` remains `10` | app | BUG-M6-001 | Open (reproduced in `feature/m06-registration-buyplant`) |
| 2027-01-01 | Member 6 (Tharani) | API-M6-016 | Logging in via `POST /api/client/public/auth/login` with a newly API-registered active client returns `200 OK` and token (SRS 5.4, 7.2) | Login returns `404 Not Found` with `"User not found"` | app | BUG-M6-002 | Open (reproduced in `feature/m06-registration-buyplant`) |
| 2027-01-01 | Member 6 (Tharani) | UI-M6-010 | After purchasing exact available stock (`2` of `2`) on `/client/plants/{id}/buy`, `availableStock` becomes `0` (SRS 7.5) | Purchase completes and appears in Admin sales, but `availableStock` remains `2` | app | BUG-M6-001 | Open (reproduced in `feature/m06-registration-buyplant`) |
| 2027-01-01 | Member 6 (Tharani) | UI-M6-016 | On `/client/plants/{id}/buy` with unit price `12.50` and quantity `10`, Total Price displays `125.00` (SRS 7.5) | Total Price displays `112.50` (off by 1 unit for quantity >= 10) | app | BUG-M6-003 | Open (reproduced in `feature/m06-registration-buyplant`) |
| 2027-01-01 | Member 6 (Tharani) | UI-M6-017 | Entering quantity `0` on `/client/plants/{id}/buy` displays `"Quantity must be greater than 0"` (SRS 7.5) | UI displays `"Quantity must be at least 1"` instead | app | BUG-M6-004 | Open (reproduced in `feature/m06-registration-buyplant`) |
