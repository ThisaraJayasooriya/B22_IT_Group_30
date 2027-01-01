# Failure log

Use one row per failure. Reproduce the problem and compare it to SRS v2.2 before opening a defect.
Remove credentials, tokens and personal information from evidence.

| Date | Owner | Test ID | Expected | Observed | Cause (app/test/data/environment/unknown) | Bug ID | Status or PR |
|---|---|---|---|---|---|---|---|
| 2027-01-01 | Member 4 (Nethmini, 224213J) | M4-UI-10 | Dismissing the "Deactivate user" confirmation dialog (`Cancel`, `X`, or `Esc`) closes the dialog, sends no deactivate request, and keeps the client `ACTIVE` (SRS v2.2 §6.6.2). | `PATCH /api/admin/users/{id}/deactivate` is still sent and the client is deactivated in all three dismiss paths (`Cancel`, `Close`, `Escape`), caused by `users.js` line 119 calling the deactivate API inside `if (!confirmed)`. API `M4-API-11` passed. | app | BUG-001 | Confirmed on Task 3 app (`feature/m04-users-access`) |
| 2027-01-01 | Member 4 (Nethmini, 224213J) | M4-UI-16 | Admin App top navigation bar reads `QA Training App · Admin` (SRS v2.2 §2.1). | Top bar renders `QA Traning App · Admin` (missing `i` in `Training`), caused by hardcoded typo in `admin-layout.js` line 44. | app | BUG-002 | Confirmed on Task 3 app (`feature/m04-users-access`) |
