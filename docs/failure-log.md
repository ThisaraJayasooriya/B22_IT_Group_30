# Failure log

Use one row per failure. Reproduce the problem and compare it to SRS v2.2 before opening a defect.
Remove credentials, tokens and personal information from evidence.

| Date | Owner | Test ID | Expected | Observed | Cause (app/test/data/environment/unknown) | Bug ID | Status or PR |
|---|---|---|---|---|---|---|---|
| 01/01/27 | 225115T (M02) | PL-API-008, PL-API-009, PL-API-011, plus POST, PUT, Add page and Edit page checks tagged `@BUG-PL-001` | A price of 0, 0.00 or "0" is rejected with "Price must be greater than 0" (SRS 6.4.2, 4.3 and 4.7) | The plant is saved with price 0.00. With several invalid fields the price error is missing. With a duplicate name the API answers 409 instead of 400 | app | BUG-PL-001 | Open (reproduced via `@BUG-PL-001`) |
| 01/01/27 | 225115T (M02) | PL-API-014, PL-UI-005, plus page size checks tagged `@BUG-PL-002` | Paging lists every plant exactly once (SRS 6.4.1 and 4.8) | Page 2 and later start one record too late, so the first plant of page 2 is never listed. Seen with page sizes 1, 2, 3, 5 and 10 | app | BUG-PL-002 | Open (reproduced via `@BUG-PL-002`) |
| 01/01/27 | 225115T (M02) | PL-UI-006, plus badge checks tagged `@BUG-PL-003` | The "Low" badge appears only when quantity is below 5 (SRS 6.4.1) | The badge is also shown at quantity 5, while the API returns lowStock=false | app | BUG-PL-003 | Open (reproduced via `@BUG-PL-003`) |
