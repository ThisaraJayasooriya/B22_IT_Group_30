# ITQA · Plant Store test automation

Use this starter for the QA Training App, SRS v2.2. It includes three shared readiness checks. The six members' assessed business cases are still to be implemented. Read [Team handoff](docs/team.md) before writing your first test.

## 1. Open the project

The initial maintainer extracts the ZIP once. Everyone else clones the merged GitHub repository. In IntelliJ IDEA, open the directory containing pom.xml, select JDK 21 as the project SDK and Maven runner JDK, and reload Maven. In VS Code, open the same folder with Java and Maven support. Use the terminal in this directory. These commands assume Maven is on PATH.

```powershell
java -version
javac -version
mvn -version
git --version
```

Install a full JDK 21, Maven 3.9.x and Git if missing. Check that Maven also reports Java 21. Use MySQL 8.x for the training app. Jenkins and the Allure command line are optional for local test runs.

## 2. Run a separate local training app

If your application already runs and passes the health check, skip to step 3. Keep the provided application files outside this Git repository. Each developer can use an independent database. The shared starter needs no login credentials.

1. Make a separate folder, for example C:\qa-training-app. Copy the supplied qa-training-app(1).jar and application(1).yml into it. Rename the copies to qa-training-app.jar and application.yml. Check file extensions in Explorer.
2. Start MySQL 8. On a new installation, run the following as a database administrator in MySQL Workbench. Replace the password placeholder first. If the schema or user already exists, check the existing settings instead of dropping or recreating anything.

```sql
CREATE DATABASE qa_training_app;
CREATE USER 'qa_user'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_LOCAL_PASSWORD';
GRANT ALL PRIVILEGES ON qa_training_app.* TO 'qa_user'@'localhost';
```

3. In the external application.yml, match spring.datasource.url to your MySQL port and schema, set spring.datasource.username and password, and replace app.jwt.secret with unique random text at least 32 characters long. Keep YAML indentation. Choose local seed credentials before first startup. Editing them later does not change existing accounts. Let the app create tables.
4. In terminal A, change to the app directory. Leave this process running.

```powershell
Set-Location C:\qa-training-app
java -jar qa-training-app.jar
```

5. Visit [health](http://localhost:8080/api/health). Expect success true, data.status UP and data.database UP. Open [Admin](http://localhost:8080/admin), [Client](http://localhost:8080/client) and [Swagger](http://localhost:8080/swagger-ui.html). An empty catalog is fine. The app folder and automation project serve different purposes.

## 3. Verify the shared project

In terminal B, change to the automation folder containing pom.xml. Use these commands from the project root. Maven downloads dependencies on the first run. Install Chromium once per machine and again if the Playwright version changes.

```powershell
mvn test-compile
mvn exec:java "-Dexec.args=install chromium"
mvn clean test
```

Expected on the starter alone: **3 tests, 0 failures, 0 errors, 0 skipped**. Two JUnit CSV rows check the health endpoint. One Cucumber UI scenario opens /admin as a guest and checks the heading and login button. The shared tests do not change plant store records. Maven clean removes old reports. Save evidence first if needed.

| Purpose | Command |
|---|---|
| Health API only | `mvn test "-Dtest=HealthApiTest"` |
| Watch the UI | `mvn test "-Dtest=RunCucumberTest" "-Dheadless=false"` |
| Different application port | `mvn clean test "-Dbase.url=http://localhost:8081"` |
| Cucumber smoke checks only | `mvn test "-Dtest=RunCucumberTest" "-Dcucumber.filter.tags=@smoke"` |
| Optional Allure viewer with Allure CLI installed | `allure serve target/allure-results` |

Open target/cucumber.html for Cucumber scenarios and target/surefire-reports for Maven results. Allure data is in target/allure-results. Failed Cucumber UI scenarios attach a screenshot when a page is available. Review screenshots before sharing.

## 4. Publish the common starter once

Create a private GitHub repository with a README on main so the first framework change can receive a review. Add all members as collaborators. If a repository exists already, use its actual default branch and keep existing work. For a completely empty remote, create a README on main first. The following PowerShell example assumes the extracted ITQA-Automation folder is beside the new clone and the only existing file is the bootstrap README.

```powershell
git clone https://github.com/OWNER/REPO.git itqa-team
Set-Location itqa-team
git switch -c setup/common-framework
Get-ChildItem -Force ..\ITQA-Automation | Where-Object { $_.Name -notin @('.git', 'target', '.idea', '.vscode') } | Copy-Item -Destination . -Recurse -Force
git status --short
mvn clean test
git add .gitignore README.md pom.xml Jenkinsfile docs src
git diff --cached --stat
git diff --cached
git commit -m "Set up shared ITQA framework and readiness checks"
git push -u origin setup/common-framework
```

Replace OWNER/REPO before running. For an existing project, merge files selectively instead of using the copy command. Check that pom.xml is at the repository root, local app files and reports are absent, and Git uses your own name and email. Open a PR to main. Ask another member to check out the branch, run the three checks, review the diff and approve. Merge after review. Share the repo URL and [member instructions](docs/team.md). Do not redistribute independent ZIP copies for development.

## 5. How the folders fit together

| Path under src/test | Responsibility |
|---|---|
| java/com/itqa/pages | Private locators, actions and UI readiness. No test assertions |
| java/com/itqa/api | REST Assured clients |
| java/com/itqa/config and resources/config.properties | Configuration loaded once, overridden by system properties |
| java/com/itqa/base and java/com/itqa/tests/{api,ui} | Direct JUnit setup and tests. The UI folder is reserved for direct JUnit checks |
| resources/features/{ui,api} and java/com/itqa/steps/{ui,api} | Cucumber scenarios and matching glue |
| java/com/itqa/hooks and java/com/itqa/utils | Scenario browser lifecycle, cleanup and failure evidence |
| java/com/itqa/runners and resources/junit-platform.properties | Cucumber discovery and reporting |
| resources/data | CSV test rows |

Cucumber is optional in Week 11. This team starter uses it for UI and supports API scenarios too. Use either a direct JUnit test or a Cucumber scenario for a given check. Do not run duplicate implementations. BrowserManager is shared within each scenario by PicoContainer. Cucumber hooks and direct JUnit base classes own separate lifecycles. JUnit reads CSV directly. Playwright handles normal action waits.

## 6. Jenkins handoff for one maintainer

After local verification, assign one CI owner. Use a trusted Jenkins agent with Java 21, Maven, browser OS dependencies, Git access, the JUnit and Allure plugins and an Allure command-line installation configured in Jenkins. The agent must reach a running training app. Localhost means the agent itself. If needed, set the correct base URL in the Maven test command in Jenkinsfile. The pipeline does not launch the app or MySQL.

Create a Pipeline from SCM using the main branch and root Jenkinsfile. Run Build Now once. Check JUnit, Cucumber and Allure results even when a test fails. Then configure a GitHub push trigger or SCM polling in the job if required. Use a dedicated lab database for CI. Never place credentials in the repository.

## Troubleshooting

- Missing browser executable: repeat the Chromium install command as the user who runs the tests.
- API connection refused: confirm terminal A is still running and compare the health URL with base.url. Use the same port for /admin and /api/health.
- Database access denied: check MySQL service, user, host and password in the external YAML. Start from its folder.
- Zero scenarios: check the feature path, tag filter and runner. A filtered run with no matches does not prove success.
- A failing scenario: check the report, verify manually, and update [the failure log](docs/failure-log.md).
