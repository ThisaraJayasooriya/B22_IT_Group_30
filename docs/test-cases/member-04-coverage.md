# Member 4 – Test Automation Coverage & Traceability Matrix

- **Member:** 4 · Nethmini (`W.N.N. Welgama`, `224213J`)
- **Modules:** User Management (`users`), Access Control (`access`)
- **Branch:** `feature/m04-users-access`
- **Cucumber Tag:** `@m04`
- **Primary References:** `QA_Training_App_SRS_v2.2`, `User Management + Access Control (Member 4).xlsx`, `Bug_Report_Member_4-224213J.docx`
- **Target Build:** Task 3 `qa-training-app.jar` (`http://localhost:8080`)

## Summary (Final Full `@m04` Run)

| Category | Test Cases | Scenario Executions | Passed | Failed (Confirmed Defects) | Errors |
|---|---:|---:|---:|---:|---:|
| API (`@api @m04`) | 15 | 15 | 15 | 0 | 0 |
| UI (`@ui @m04`) | 16 | 19 | 15 | 4 | 0 |
| **Total (`@m04`)** | **31** | **34** | **30** | **4** | **0** |

- Original manual test cases: **30** (`M4-API-01`–`M4-API-15`, `M4-UI-01`–`M4-UI-15`)
- Additional regression test cases created: **1** (`M4-UI-16` for `BUG-002`)
- `M4-UI-10` is data-driven across 3 dialog dismissal paths (`Cancel`, `Close`, `Escape`).
- `M4-UI-12` is data-driven across 2 password paths (`correct`, `wrong`).

## API Test Coverage (`15 / 15` Passed)

| Test ID | Feature File | Tags | Scenario | Status |
|---|---|---|---|---|
| `M4-API-01` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-01` | Admin lists client users with default parameters | PASS |
| `M4-API-02` | `features/api/access/access-api.feature` | `@api @m04 @access @M4-API-02` | List users without a token (`401`) | PASS |
| `M4-API-03` | `features/api/access/access-api.feature` | `@api @m04 @access @M4-API-03` | List users with a Client token (`403`) | PASS |
| `M4-API-04` | `features/api/access/access-api.feature` | `@api @m04 @access @M4-API-04` | List users with an invalid token (`401`) | PASS |
| `M4-API-05` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-05` | Search users by partial upper-case text (`USER`) | PASS |
| `M4-API-06` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-06` | Filter users by `INACTIVE` status | PASS |
| `M4-API-07` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-07` | Sort users by `username` ascending | PASS |
| `M4-API-08` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-08` | Reject invalid `sortBy` value (`400`) | PASS |
| `M4-API-09` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-09` | Reject page number below 1 (`400`) | PASS |
| `M4-API-10` | `features/api/access/access-api.feature` | `@api @m04 @access @M4-API-10` | Client token cannot deactivate a user (`403`) | PASS |
| `M4-API-11` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-11` | Admin deactivates an Active client (`200`) | PASS |
| `M4-API-12` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-12` | Deactivate an already Inactive client (`409`) | PASS |
| `M4-API-13` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-13` | Admin activates an Inactive client (`200`) | PASS |
| `M4-API-14` | `features/api/users/users-api.feature` | `@api @m04 @users @M4-API-14` | Admin account cannot be deactivated (`404`) | PASS |
| `M4-API-15` | `features/api/access/access-api.feature` | `@api @m04 @access @M4-API-15` | Old token of a deactivated client is invalidated (`401`) | PASS |

## UI Test Coverage (`14 / 16` Test Cases Passed, `2` Confirmed Defects)

| Test ID | Feature File | Tags | Scenario | Status |
|---|---|---|---|---|
| `M4-UI-01` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-01` | Admin views the client user list | PASS |
| `M4-UI-02` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-02` | Status badges and available action match user status | PASS |
| `M4-UI-03` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-03` | Search by partial username case-insensitive (`USE`) | PASS |
| `M4-UI-04` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-04` | Search by partial email (`QATRAINING`) | PASS |
| `M4-UI-05` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-05` | Search with no matching user (`No users found`) | PASS |
| `M4-UI-06` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-06` | Filter users by status (`ALL`, `INACTIVE`, `ACTIVE`) | PASS |
| `M4-UI-07` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-07` | Sort by Username ascending then descending | PASS |
| `M4-UI-08` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-08` | Paginate more than 10 client accounts | PASS |
| `M4-UI-09` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-09` | Deactivate a client and confirm | PASS |
| `M4-UI-10` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-10 @regression @BUG-001` | Dismissing deactivate user dialog (`Cancel`, `Close`, `Escape`) must not deactivate the client | **FAIL (`BUG-001` ×3)** |
| `M4-UI-11` | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-11` | Activate a client without a confirmation prompt | PASS |
| `M4-UI-12` | `features/ui/access/access-ui.feature` | `@ui @m04 @access @M4-UI-12` | Inactive client login behavior (`correct`, `wrong`) | PASS (2/2) |
| `M4-UI-13` | `features/ui/access/access-ui.feature` | `@ui @m04 @access @M4-UI-13` | Logged-in client is logged out when deactivated | PASS |
| `M4-UI-14` | `features/ui/access/access-ui.feature` | `@ui @m04 @access @M4-UI-14` | Unauthenticated visitor opening `/admin/users` redirects to login | PASS |
| `M4-UI-15` | `features/ui/access/access-ui.feature` | `@ui @m04 @access @M4-UI-15` | Guest opens `/client/purchases` and returns after login | PASS |
| `M4-UI-16` *(New)* | `features/ui/users/users-ui.feature` | `@ui @m04 @users @M4-UI-16 @regression @BUG-002` | Admin App header displays `"QA Training App · Admin"` | **FAIL (`BUG-002`)** |

## Bug-to-Test-Case Traceability Matrix

| Bug ID | Severity / Priority | Component | Summary | Automated Coverage | Verified Result |
|---|---|---|---|---|---|
| `BUG-001` | Major / High | UI (`users.js:119`) | Cancel / X / Esc on "Deactivate user" dialog still calls `PATCH /api/admin/users/{id}/deactivate` and deactivates the client. | `M4-UI-10` (UI regression across `Cancel`, `Close`, `Escape`); `M4-API-11` (API baseline passes) | Reproduced (`3/3` examples fail with assertion on unexpected `PATCH /deactivate`) |
| `BUG-002` | Minor / Low | UI (`admin-layout.js:44`) | Admin App top bar misspells product name as `"QA Traning App · Admin"`. | `M4-UI-16` (new regression test added because no manual TC existed) | Reproduced (`expected: <QA Training App · Admin> but was: <QA Traning App · Admin>`) |
