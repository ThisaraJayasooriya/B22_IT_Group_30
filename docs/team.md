# Team handoff

The six assignments and original IDs come from the submitted manual test sheets. The folder names below are proposed conventions. Confirm any updated cases against SRS v2.2 before implementation.

| Member | Scope | Folders | Example existing IDs |
|---|---|---|---|
| 1 · Kavindu | Category Management and Dashboard | `categories`, `dashboard` | TC-M1-API-01, TC-M1-UI-01 |
| 2 · Dilmini | Plant Management | `plants` | PL-API-001, PL-UI-001 |
| 3 · Anjalee | Sales Management and My Purchases | `sales`, `purchases` | M03-API-001, M03-UI-001 |
| 4 · Nethmini | User Management and Access Control | `users`, `access` | M4-API-01, M4-UI-01 |
| 5 · Thisara | Plant Catalog and Plant Details | `catalog`, `details` | M05_API_001, M05_UI_001 |
| 6 · Tharani | Registration and Buy Plant | `registration`, `buyplant` | API-M6-001, UI-M6-001 |

## First task after the shared PR is merged

1. Clone the repository. Open the folder with pom.xml and run the README setup once on your own machine. Confirm all three starter checks pass.
2. Pick one case from your module. Check its preconditions, expected result and defect mapping against the revised SRS. Coordinate shared test data and login helpers. Use a local training database with disposable data.
3. Update main and create a branch per task. For example, Anjalee could use the following.

```bash
git switch main
git pull --ff-only
git switch -c feature/m03-sales-list
```

4. For a sales UI case, add a scenario under `src/test/resources/features/ui/sales/`, Java glue under `src/test/java/com/itqa/steps/ui/sales/` and page actions in `pages/SalesPage.java` under the same Java package root. For a sales API case, use `features/api/sales/`, `steps/api/sales/` and `api/SalesApi.java`. Replace sales with your assigned folder. The empty .gitkeep files only preserve folders in Git.
5. Tag UI scenarios with `@ui` so hooks start the browser. Use `@api` alone for API scenarios. Add the exact original ID, e.g. `@M03-UI-001`, and the matching defect ID if one exists. Use unique, reusable step phrases across the suite. Cucumber matches all steps globally. Check for duplicates before adding new ones.
6. Inject BrowserManager through the step class constructor. Access the page in a step after the hook has run. Page classes own private locators, user actions and readiness waits. Put assertions in Then steps or JUnit tests. API clients return responses. Avoid hardcoded sleeps and static shared test state.
7. Run the selected scenario, then the full suite. Verify the case name appears in the report. Keep true product failures visible and record them in docs/failure-log.md. Cover reported bugs with existing cases or add missing regression cases.

```bash
mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@M03-UI-001"
mvn clean test
```

8. Stage only your files, inspect the diff and commit each test with its ID. Include a real Bug ID only when relevant. The sample commit assumes you implemented this case.

```bash
git add src/test/resources/features/ui/sales src/test/java/com/itqa/steps/ui/sales src/test/java/com/itqa/pages/SalesPage.java
git diff --cached
git commit -m "M03-UI-001 Verify sales table columns"
git push -u origin feature/m03-sales-list
```

9. Open a PR to main with test IDs, results, known failures and evidence. Ask a teammate to review. Check scope, test independence, assertions, secrets, duplication and usability on a fresh clone. Keep individual commits when merging if contribution history matters. Each member needs at least one reviewed PR. Only one person should edit a shared page object at a time.

## Shared work

Coordinate changes to pom.xml, hooks, configuration, runners and Jenkinsfile in separate PRs. Reuse common login actions. Keep local secrets outside version control and inject test account values through environment variables when implementing authenticated scenarios. Never copy credentials into feature files or reports.
