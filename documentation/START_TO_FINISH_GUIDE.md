# Start-to-finish project guide

This is the short path for building, running, demonstrating, and explaining the project. Use [PRESENTATION_AND_VIVA.md](PRESENTATION_AND_VIVA.md) for the full topic notes and viva answers, and [CODE_WALKTHROUGH.md](CODE_WALKTHROUGH.md) when you want to explain Java syntax line by line.

## One-command full run

From the repository root, run:

```sh
./run-project.sh
```

This starts WebGoat, waits for it to respond, runs Selenium, Cypress, and the three JMeter plans, then refreshes the reports. It prints a summary and report paths at the end. Required tools must be installed first: Docker Desktop, Java 21, Maven, Node/npm, Chrome, and JMeter. Old raw JMeter result files are kept in the local `reports/jmeter/archive/`; generated HTML dashboards are regenerated. Jenkins remains a separate CI demonstration requiring a configured Jenkins agent/job.

## 1. What the project is

The case study is OWASP WebGoat, a deliberately vulnerable application for security training. Our project is a **software quality assurance test framework around a local WebGoat instance**. We check selected login and registration behavior, run small local HTTP load profiles, and save evidence so another person can repeat and review the checks.

The project does not try to prove that WebGoat is secure. It checks a limited set of expected behaviors in the training app.

### Simple 30-second introduction

“I built a quality assurance project for the OWASP WebGoat case study. WebGoat runs locally in Docker. Selenium with TestNG and Page Object Model runs six browser checks, Cypress runs one independent browser check, and JMeter runs three small load profiles. ExtentReports, screenshots, logs, a defect register, and a traceability matrix preserve the results. The Jenkins pipeline is written to run these checks, but a configured Jenkins worker is still needed to demonstrate a Jenkins job.”

## 2. Assignment checklist

| Requirement | Project result | Status |
|---|---|---|
| Selenium POM framework and six scenarios | Java, Selenium, TestNG; TC01–TC06 | Implemented and rerun: 6 passed |
| One Cypress scenario | CY01 login-page check | Implemented and rerun: 1 passed |
| Three JMeter scenarios | Baseline, normal, higher local load | Implemented and run: 100/200/500 samples, zero errors |
| Extent reports | HTML report with test results and screenshot links | Generated |
| Screenshots and logs | One PNG for each Selenium test; execution log | Generated |
| Defect report | Editable register with no confirmed defect in tested scope | Complete |
| Traceability matrix | R1–R8 mapped to tests and evidence | Complete |
| Jenkins pipeline | `Jenkinsfile` with build, test, and archive stages | Authored; needs a configured worker/job to run |

The last row is the one operational step not demonstrated as a live Jenkins build. Do not say that Jenkins ran this project until a configured Jenkins job has actually completed.

## 3. Start WebGoat and show it live

From the project folder, run:

```sh
docker compose up -d
```

Open <http://127.0.0.1:8090/WebGoat/>. The app should show the login page. An HTTP 302 redirect from `/WebGoat/` to `/WebGoat/login` is expected. WebWolf is at <http://127.0.0.1:9091/WebWolf/>.

The app is intentionally vulnerable, so the project binds it to `127.0.0.1` on your computer. Run the provided tests only against this local instance or another instance you are authorized to test. Do not register an account just to demonstrate the current suite; TC05 checks the form while leaving the terms checkbox unchecked.

To stop WebGoat without deleting its container:

```sh
docker compose stop
```

To start it again:

```sh
docker compose start
```

## 4. Run the tests in the demo

### Selenium + TestNG

Use Java 21, then run from the project folder. On this Mac:

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
mvn -f selenium-automation/pom.xml clean test
```

Expected final summary: **Tests run: 6, Failures: 0, Errors: 0** and **BUILD SUCCESS**.

### Cypress

```sh
cd cypress-automation
npm ci
env -u ELECTRON_RUN_AS_NODE npm run cy:run
```

Expected final summary: **1 passing**. `env -u` clears one inherited environment setting for that command only; it does not change the shell configuration.

### JMeter

The plan files are `jmeter/baseline-load-test.jmx`, `jmeter/normal-load-test.jmx`, and `jmeter/higher-load-test.jmx`. Follow [jmeter/README.md](../jmeter/README.md) to run them. Each plan writes raw JTL samples and an HTML dashboard. The profiles use 5, 20, and 50 virtual users. These short runs are classroom demonstrations, not production capacity tests.

## 5. How to tell whether a test passed or failed

| Where to look | Pass | Fail |
|---|---|---|
| Maven terminal | `BUILD SUCCESS`; 6 tests and 0 failures | `BUILD FAILURE`; inspect the failing test name and exception |
| Cypress terminal | `1 passing` | `failing` and a Cypress error with the failing assertion/command |
| Extent HTML | Test row marked Pass | Test row marked Fail; open details and screenshot link |
| Screenshot and log folders | Evidence of the completed run | Screenshot captures the page state; log gives the execution events |
| JMeter report | Zero sample errors for this run | Nonzero error count or failed response assertion; inspect JTL and dashboard |

A failed automation test means “the check did not meet its expected result.” It does **not** automatically mean the application has a product defect. First determine whether the cause is an app behavior change, a selector/wait problem, a stopped app, browser setup, or a test-data issue. Record a product defect only after repeating the behavior and capturing evidence.

During final verification, TC04 once encountered Selenium's `StaleElementReferenceException` because WebGoat replaced the form after a rejected login. I changed the page-object check to look up the fields again while waiting, then reran the suite successfully (6/6). This was a resolved **automation timing issue**, not a confirmed WebGoat defect. It is a useful example if asked how you debug a failed run.

## 6. Explain the six Selenium cases

| ID | Easy explanation: what it checks |
|---|---|
| TC01 | Opening WebGoat sends an anonymous visitor to login. |
| TC02 | Login fields and the Sign in button are visible. |
| TC03 | An empty login submission does not create a logged-in session. |
| TC04 | Synthetic invalid credentials do not enter the training area. |
| TC05 | Registration fields and terms appear; consent remains unchecked. |
| TC06 | Direct access to the training start route redirects an anonymous visitor to login. |

CY01 independently checks that the login interface and registration link are available. JT01–JT03 send increasing numbers of local HTTP requests and record response samples, errors, and timing.

## 7. Project flow from start to finish

```text
Docker starts local WebGoat
        ↓
Maven compiles Java and starts TestNG
        ↓
TestNG starts Chrome → test calls a Page Object → Selenium performs actions
        ↓
Assertions decide pass/fail → listener/report + screenshots + logs
        ↓
Cypress runs its browser check; JMeter runs its three request profiles
        ↓
RTM links assignment requirements to tests and evidence
        ↓
Jenkinsfile describes how a configured CI worker can repeat and archive the checks
```

## 8. Folder and file map

| Folder/file | What it does |
|---|---|
| `compose.yaml` | Starts the local, pinned WebGoat container on loopback ports. |
| `selenium-automation/pom.xml` | Java version, library versions, and Maven test build. |
| `selenium-automation/testng.xml` | Selects the six Selenium tests and the reporting listener. |
| `selenium-automation/src/main/java/edu/stqa/config/` | Loads the app URL and creates Chrome. |
| `selenium-automation/src/main/java/edu/stqa/pages/` | Page Objects store locators and browser actions. |
| `selenium-automation/src/main/java/edu/stqa/utils/` | Logging, screenshot capture, and artifact paths. |
| `selenium-automation/src/main/java/edu/stqa/reports/` | Creates ExtentReports. |
| `selenium-automation/src/test/java/edu/stqa/tests/` | Test setup/teardown and six test scenarios. |
| `selenium-automation/src/test/java/edu/stqa/listeners/` | Sends TestNG outcomes into the Extent report. |
| `cypress-automation/cypress/e2e/login.cy.js` | The CY01 Cypress scenario. |
| `jmeter/*.jmx` | Three editable JMeter test plans. |
| `reports/extent/`, `reports/jmeter/` | Generated HTML and raw JTL test results. |
| `screenshots/`, `logs/` | Browser evidence and execution log. |
| `documentation/` | Scope, test cases, results, defect report, RTM, code and viva guides. |
| `outputs/webgoat-case52/` | Presentation deck and editable QA workbooks. |
| `Jenkinsfile` | CI stages and artifact archiving instructions. |

## 9. Important technical terms in plain words

- **SUT:** system under test; here, the local WebGoat application.
- **POM:** Page Object Model; a pattern that keeps page selectors/actions in page classes so the tests can focus on behavior.
- **Locator:** a rule for finding a page element, such as an ID or CSS selector.
- **WebDriver:** Selenium's browser-control interface.
- **Explicit wait:** wait up to a set time for a page condition instead of sleeping for a guessed duration.
- **Assertion:** a check that compares what happened with what should happen.
- **TestNG:** organizes Java tests, setup/teardown, assertions, and listeners.
- **Maven:** downloads the pinned Java dependencies, compiles the code, and runs the test suite.
- **Cypress:** JavaScript browser-test framework used here for one independent UI check.
- **JMeter thread:** one simulated virtual user executing the configured requests.
- **Ramp-up:** how long JMeter takes to start all configured users.
- **Sample:** one recorded request/response measurement.
- **ExtentReports:** HTML summary of test outcomes and evidence.
- **Log:** timestamped execution notes useful for troubleshooting.
- **Defect:** a reproducible mismatch between an expected and actual product result.
- **Severity:** how much impact a defect causes; **priority:** how urgently it should be fixed.
- **RTM:** Requirements Traceability Matrix; maps each assignment requirement to a test or artifact.
- **Jenkins pipeline:** repeatable build/check steps run by Jenkins; this project has the pipeline file, not a completed job run.
- **Docker Compose:** starts the WebGoat container with a repeatable local configuration.

## 10. Why automation, and what else could be tested?

The same regression steps can be done manually. Manual testing is good for exploration, visual judgment, accessibility and usability. Automation is useful when checks need to be repeated consistently after changes or in CI. It costs time to write and maintain, and it cannot discover behavior outside the checks you programmed.

Good next tests after the current scope: successful login/logout with a locally created training account; required-field and boundary validation; registration validation without accepting terms unless the operator chooses to do so; browser-size/accessibility checks; multiple runs with p90/p95 latency comparisons; and additional authorized WebGoat lesson journeys. Each new test should have explicit setup, expected result, and evidence.

## 11. What to say about current limits

- The six Selenium checks and one Cypress check focus on unauthenticated public pages.
- No authenticated lesson journey is covered yet.
- The JMeter results are one short local run per profile, not production benchmarks.
- No confirmed WebGoat product defect was observed in the executed scope.
- The Jenkinsfile is ready for review; a configured Jenkins worker and successful job run are still needed to claim CI execution.
