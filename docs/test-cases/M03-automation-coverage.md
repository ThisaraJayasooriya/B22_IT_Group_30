# Member 3 automation coverage

Scope: Sales Management and My Purchases. Owner: Anjalee (225005G).
Result of the run on 2027-01-01 against the Task 3 application build: 33 scenarios, 25 passed, 8 failed, 0 skipped. All 8 failures are reported application defects.

## Coverage

| Test ID | Title | Layer | Result | Defect |
|---|---|---|---|---|
| M03-API-001 | Create valid Admin sale | API | Passed | |
| M03-API-002 | Reject missing plant | API | Passed | |
| M03-API-003 | Reject zero quantity | API | Passed | |
| M03-API-004 | Reject fractional quantity | API | Passed | |
| M03-API-005 | Reject quantity above stock | API | Passed | |
| M03-API-006 | Reject out-of-stock sale | API | Passed | |
| M03-API-007 | Sell exact available stock | API | Passed | |
| M03-API-008 | Delete Admin sale and restore stock | API | Passed | |
| M03-API-009 | Reject nonexistent sale deletion | API | Passed | |
| M03-API-010 | Search sales by partial plant name | API | Passed | |
| M03-API-011 | Filter sales by Client customer type | API | Passed | |
| M03-API-012 | Sort and paginate sales by total price | API | Passed | |
| M03-API-013 | Retrieve only own purchase history | API | Failed | BUG-M5-002 |
| M03-API-014 | Preserve historical purchase prices | API | Passed | |
| M03-API-015 | Remove deleted Client purchase from history | API | Failed | BUG-M6-001 |
| M03-API-016 | Accept leap days in sold date filters (new) | API | Failed | BUG-M3-001 |
| M03-UI-001 | Display sales columns and default order | UI | Passed | |
| M03-UI-002 | Search sales by customer | UI | Passed | |
| M03-UI-003 | Filter sales by sold date | UI | Passed | |
| M03-UI-004 | Paginate sales list | UI | Passed | |
| M03-UI-005 | Sort sales by total price | UI | Passed | |
| M03-UI-006 | Show only in-stock plants in dropdown | UI | Passed | |
| M03-UI-007 | Complete Admin sale | UI | Passed | |
| M03-UI-008 | Validate missing quantity | UI | Passed | |
| M03-UI-009 | Validate quantity exceeding stock | UI | Passed | |
| M03-UI-010 | Confirm sale deletion and restore stock | UI | Passed | |
| M03-UI-011 | Cancel sale deletion | UI | Passed | |
| M03-UI-012 | Display own purchase details | UI | Failed | BUG-M5-002 |
| M03-UI-013 | Show empty purchase history | UI | Failed | BUG-M5-002 |
| M03-UI-014 | Preserve displayed purchase price after update | UI | Passed | |
| M03-UI-015 | Remove purchase after Admin deletes sale | UI | Failed | BUG-M6-001 |
| M03-UI-016 | Accept a leap day in sold date filters (new) | UI | Failed | BUG-M3-001 |
| M03-UI-017 | Show purchase date in Sri Lanka time (new) | UI | Failed | BUG-M3-002 |

## Bug traceability

| Bug ID | Owner | Regression tests | Related manual case |
|---|---|---|---|
| BUG-M3-001 | Member 3 | M03-API-016, M03-UI-016 | M03-UI-003 |
| BUG-M3-002 | Member 3 | M03-UI-017 | M03-UI-012 |
| BUG-M5-002 | Member 5 | Also detected by M03-API-013, M03-UI-012, M03-UI-013 | |
| BUG-M6-001 | Member 6 | Also detected by M03-API-015, M03-UI-015 | |

## Differences from the manual cases

- Plant names carry a unique suffix. Each scenario creates its own plants and sales and removes them afterwards. Cases that need exactly 12 sales search for that suffix.
- M03-UI-003: the application cannot create backdated sales. The test uses the actual sale day, then the days before and after, instead of 24 and 25 November 2026. Days follow Sri Lanka time, as the bug report cites from SRS v2.2, not UTC as in the v2.1 manual case.
- M03-UI-013: another client has a purchase, so the result does not depend on existing records.
- M03-UI-014: the price change goes through the admin API, because the plant form belongs to Member 2.
- M03-API-015 and M03-UI-015 do not check the reduced stock first. BUG-M6-001 makes that precondition impossible, and the final stock check still detects it.
- New clients are registered as the web page does it. BUG-M6-002 blocks login for accounts registered directly through the API. Users cannot be deleted, so these clients are deactivated afterwards.

## Running the tests

The application must be the Task 3 build, which includes the web pages. At least one sub-category must exist. Credentials come from the local `.env` file or environment variables.

```powershell
mvn clean test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@m03"
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@m03 and @api"
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@m03 and @ui"
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@m03 and @regression"
```
