# Failure log

Use one row per failure. Reproduce the problem and compare it to SRS v2.2 before opening a defect.
Remove credentials, tokens and personal information from evidence.

| Date | Owner | Test ID | Expected | Observed | Cause (app/test/data/environment/unknown) | Bug ID | Status or PR |
|---|---|---|---|---|---|---|---|
| 2027-01-01 | 225057P (M01) | TC-M1-UI-16 | Dashboard Client Users "View users" link navigates to `/admin/users` (SRS 6.2) | Navigated to `/admin/plants` because link `href` points to `/admin/plants` | app | BUG-001 | Open (reproduced via `@BUG-001`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-17 | Category List "Reset" button clears the search input field to `""` (SRS 2.4) | Search input value remained `"zzznomatch"` after clicking Reset | app | BUG-002 | Open (reproduced via `@BUG-002`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-18 | Category List footer summary displays `"Showing 1 of 1 categories"` for 1 record (SRS 2.4) | Displayed `"Showing 1 of 1 category"` | app | BUG-003 | Open (reproduced via `@BUG-003`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-19 | Deleting an unused main category removes it from the Parent category filter dropdown without page reload | Deleted main category remained listed in Parent filter dropdown until reload | app | BUG-004 | Open (reproduced via `@BUG-004`) |
| 2027-01-01 | 225057P (M01) | TC-M1-UI-20 | Admin header brand title displays `"QA Training App · Admin"` (SRS 2.1) | Displayed `"QA Traning App · Admin"` (missing `"i"` in Training) | app | BUG-005 | Open (reproduced via `@BUG-005`) |
