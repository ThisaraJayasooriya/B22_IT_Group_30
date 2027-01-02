# Failure log

Use one row per failure. Reproduce the problem and compare it to SRS v2.2 before opening a defect.
Remove credentials, tokens and personal information from evidence.

| Date | Owner | Test ID | Expected | Observed | Cause (app/test/data/environment/unknown) | Bug ID | Status or PR |
|---|---|---|---|---|---|---|---|
| 2027-01-01 | Member 4 (Nethmini, 224213J) | M4-UI-10 | Dismissing the "Deactivate user" confirmation dialog (`Cancel`, `X`, or `Esc`) closes the dialog, sends no deactivate request, and keeps the client `ACTIVE` (SRS v2.2 §6.6.2). | `PATCH /api/admin/users/{id}/deactivate` is still sent and the client is deactivated in all three dismiss paths (`Cancel`, `Close`, `Escape`), caused by `users.js` line 119 calling the deactivate API inside `if (!confirmed)`. API `M4-API-11` passed. | app | BUG-001 | Confirmed on Task 3 app (`feature/m04-users-access`) |
| 2027-01-01 | Member 4 (Nethmini, 224213J) | M4-UI-16 | Admin App top navigation bar reads `QA Training App · Admin` (SRS v2.2 §2.1). | Top bar renders `QA Traning App · Admin` (missing `i` in `Training`), caused by hardcoded typo in `admin-layout.js` line 44. | app | BUG-002 | Confirmed on Task 3 app (`feature/m04-users-access`) |
| 2027-01-01 | Anjalee | M03-API-016 | Leap days accepted in soldFrom and soldTo with HTTP 200 | HTTP 500 "Unexpected server error" for all 5 leap-day ranges | app | BUG-M3-001 | Open |
| 2027-01-01 | Anjalee | M03-UI-016 | Filtering by 2024-02-29 shows "No sales found" | Red alert "Unexpected server error" | app | BUG-M3-001 | Open |
| 2027-01-01 | Anjalee | M03-UI-017 | Purchase date in Sri Lanka time | Purchase date shown 5 hours 30 minutes early | app | BUG-M3-002 | Open |
| 2027-01-01 | Anjalee | M03-API-013 | Client receives only own purchases | Another client's purchase is included | app | BUG-M5-002 | Open |
| 2027-01-01 | Anjalee | M03-UI-012 | Client sees only own purchases | Another client's purchase is displayed | app | BUG-M5-002 | Open |
| 2027-01-01 | Anjalee | M03-UI-013 | New client sees the empty purchase message | Another client's purchase is displayed | app | BUG-M5-002 | Open |
| 2027-01-01 | Anjalee | M03-API-015 | Stock returns to 15 after the sale is deleted | Stock is 18 because the purchase never reduced it | app | BUG-M6-001 | Open |
| 2027-01-01 | Anjalee | M03-UI-015 | Stock returns to 3 after the sale is deleted | Stock is 4 because the purchase never reduced it | app | BUG-M6-001 | Open |
| 01/01/27 | 225115T (M02) | PL-API-008, PL-API-009, PL-API-011, plus POST, PUT, Add page and Edit page checks tagged `@BUG-PL-001` | A price of 0, 0.00 or "0" is rejected with "Price must be greater than 0" (SRS 6.4.2, 4.3 and 4.7) | The plant is saved with price 0.00. With several invalid fields the price error is missing. With a duplicate name the API answers 409 instead of 400 | app | BUG-PL-001 | Open (reproduced via `@BUG-PL-001`) |
| 01/01/27 | 225115T (M02) | PL-API-014, PL-UI-005, plus page size checks tagged `@BUG-PL-002` | Paging lists every plant exactly once (SRS 6.4.1 and 4.8) | Page 2 and later start one record too late, so the first plant of page 2 is never listed. Seen with page sizes 1, 2, 3, 5 and 10 | app | BUG-PL-002 | Open (reproduced via `@BUG-PL-002`) |
| 01/01/27 | 225115T (M02) | PL-UI-006, plus badge checks tagged `@BUG-PL-003` | The "Low" badge appears only when quantity is below 5 (SRS 6.4.1) | The badge is also shown at quantity 5, while the API returns lowStock=false | app | BUG-PL-003 | Open (reproduced via `@BUG-PL-003`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-16 | Dashboard Client Users "View users" link navigates to `/admin/users` (SRS 6.2) | Navigated to `/admin/plants` because link `href` points to `/admin/plants` | app | BUG-001 | Open (reproduced via `@BUG-001`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-17 | Category List "Reset" button clears the search input field to `""` (SRS 2.4) | Search input value remained `"zzznomatch"` after clicking Reset | app | BUG-002 | Open (reproduced via `@BUG-002`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-18 | Category List footer summary displays `"Showing 1 of 1 categories"` for 1 record (SRS 2.4) | Displayed `"Showing 1 of 1 category"` | app | BUG-003 | Open (reproduced via `@BUG-003`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-19 | Deleting an unused main category removes it from the Parent category filter dropdown without page reload | Deleted main category remained listed in Parent filter dropdown until reload | app | BUG-004 | Open (reproduced via `@BUG-004`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-20 | Admin header brand title displays `"QA Training App · Admin"` (SRS 2.1) | Displayed `"QA Traning App · Admin"` (missing `"i"` in Training) | app | BUG-005 | Open (reproduced via `@BUG-005`) |
