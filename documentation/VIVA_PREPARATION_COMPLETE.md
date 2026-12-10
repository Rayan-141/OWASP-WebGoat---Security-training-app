# Complete STQA Viva Preparation — WebGoat Case Study 52

This is a beginner-friendly answer guide for the project and the questions in the viva preparation sheet. It describes the implementation in this repository. For viva answers, use the first-person wording as a guide and be honest about which items have been executed versus prepared as code.

## 1. Quick opening answers

### What is the project?

“This is a software quality assurance and test automation project for OWASP WebGoat, a deliberately vulnerable web application used for security education. I run WebGoat locally and check selected login and registration behavior with Selenium and Cypress, exercise the login page with three small JMeter load profiles, and save reports and evidence. A Jenkinsfile describes how these checks can be run in a CI pipeline.”

### Main objective and problem statement

The objective is to demonstrate repeatable functional browser tests, a small performance test, clear evidence, requirement-to-test traceability, and a pipeline definition for a training application. Repeating checks by hand is slow and can be inconsistent. This project automates a defined subset, records outcomes, and makes the checks easier to repeat after a change.

It does **not** implement WebGoat itself, prove WebGoat secure, or perform a full security audit. The WebGoat application is the system under test (SUT); this repository contains the QA framework and supporting documents.

### Why WebGoat?

WebGoat is an intentionally vulnerable teaching application. It provides a controlled way to learn how web applications behave and how to test them. We selected it because the assignment names OWASP WebGoat and because a local training target lets us demonstrate QA without testing an unrelated public service. We test the local instance or another target only when its owner authorizes it.

### What problem does this project solve?

It reduces repetitive checking of a few important public workflows and produces evidence that can be reviewed: pass/fail results, screenshots, logs, JMeter measurements, test case definitions, a defect register, and a traceability matrix. It helps a student or QA team spot regressions in the tested scope. It does not automatically fix application defects.

### Target users and real-world application

The direct users are students, instructors, and QA engineers learning or demonstrating test automation. The same patterns—page objects, assertions, reports, controlled load profiles, and CI pipelines—are used by software teams to run regression checks against an application they own. This particular test suite is educational and limited; it is not a production monitoring or capacity certification system.

### Unique features, scope, advantages and limitations

The project brings together the four requested tools (Selenium, Cypress, JMeter, Jenkins) with POM, ExtentReports, screenshots, logs, defect tracking, RTM, a local WebGoat setup, and student-facing documentation. Its advantage is a repeatable, inspectable workflow. Its limits are that browser coverage is small, most cases are anonymous-user checks, only one Cypress case exists, JMeter results are short laptop runs, and a Jenkinsfile alone is not proof of a completed Jenkins build.

## 2. Case study and requirements

### What was the given case study?

Case Study 52 is “OWASP WebGoat — Security training app.” The assignment asks for a Page Object Model Selenium framework with six critical scenarios, one Cypress scenario, three JMeter load scenarios, Extent reports, screenshots and logging, a defect report, a traceability matrix, and a Jenkins pipeline.

### Existing system and proposed solution

The existing system is WebGoat, which supplies the application and its login/registration pages. The proposed solution is a separate QA project that tests selected behavior and records what happened. Manual testing remains useful for exploration and visual judgment. Automation makes these selected checks repeatable and can run them in a pipeline.

### Requirements and expected outcomes

| Requirement | Project implementation / expected evidence |
|---|---|
| Selenium POM and 6 scenarios | Java + Selenium + TestNG; six cases TC01–TC06 |
| Cypress and 1 scenario | CY01 checks login UI controls |
| JMeter and 3 scenarios | Baseline, normal, higher profiles; `.jmx`, `.jtl`, and HTML reports |
| Extent report | HTML report with test name, status, details, timing, screenshot references |
| Screenshots and logs | Selenium captures per-test evidence; execution log records events |
| Defect report | Register in `documentation/DEFECT_REPORT.md` and workbook |
| Traceability | `documentation/RTM.md` and workbook map requirements to checks/evidence |
| Jenkins pipeline | Root `Jenkinsfile` defines stages; a configured Jenkins agent/job is required to execute it |

The latest previously recorded Selenium and Cypress runs were 6/6 and 1/1 passing. The three recorded JMeter runs contained 100, 200, and 500 samples respectively, with zero errors in those runs. These are historical project results, not a promise that a future run will match. No confirmed product defect was found within the tested scope. The pipeline is authored; only say it ran successfully if you have a corresponding Jenkins build in front of you.

## 3. Architecture and complete working flow

### Architecture in plain language

```text
Student / reviewer
        │ starts tests or reviews saved artifacts
        ▼
QA project in this repository ── Docker Compose starts ──► local WebGoat (SUT)
        │                                                     │
        ├─ Selenium + TestNG + Page Objects ── Chrome/WebDriver┤
        ├─ Cypress browser test ──────────────────────────────┤
        ├─ JMeter HTTP requests ──────────────────────────────┘
        │
        └─ assertions, HTML reports, screenshots, logs, JTL results
                         │
                         └─ Jenkinsfile describes repeatable stages and archives
```

The repository is mainly a test client. WebGoat supplies its own front end, server-side application logic, and internal persistence. Our browser tests communicate with it through the browser and HTTP; JMeter sends HTTP requests. Jenkins, when configured, checks out the repository, calls the tools, and collects output artifacts.

### Step-by-step execution and request/response

1. Docker Compose starts the local WebGoat service on loopback port 8090. WebWolf is mapped to 9091 for WebGoat training exercises.
2. A Selenium or Cypress test opens a WebGoat URL. The browser sends an HTTP request; WebGoat returns a page or redirect, which the browser renders.
3. Selenium locates controls using IDs/CSS selectors held in Page Objects, enters synthetic test data or clicks controls, and waits for elements to appear.
4. TestNG assertions compare actual browser state (for example, current URL or visible fields) with expected state. A failed assertion marks that test failed.
5. TestNG lifecycle/listener code records results; teardown captures a screenshot, logs the outcome, and closes the browser. ExtentReports writes a browsable HTML report.
6. Cypress independently opens the login page and checks the title, fields, submit button, and registration link.
7. Each JMeter plan starts virtual users and sends `GET /WebGoat/login`. JMeter records request timing, response code, success/error, and other sample data to a JTL file; its report generator creates an HTML dashboard.
8. Jenkins can run the defined stages on an agent with Java, Maven, Node/npm, Chrome, and JMeter installed and with network access to the target. Its post section publishes test results and archives evidence.

### Inputs, outputs, and component communication

Inputs include the WebGoat base URL, selectors, expected assertions, synthetic invalid login values for TC04, and JMeter thread/ramp-up/loop settings. Outputs include pass/fail status, console/Surefire output, Extent HTML, PNG screenshots, execution logs, JMeter `.jtl` samples and HTML dashboards, and archived pipeline artifacts. Test code passes browser actions to Selenium WebDriver; WebDriver controls Chrome; Chrome makes requests to WebGoat. JMeter directly makes HTTP requests. No custom REST API or database connector is implemented by this project.

### Front end, back end, database

The front end and back end belong to WebGoat. This project does not build a separate product UI or application server; `docs/index.html` is a static project information page. WebGoat handles its own storage and session behavior. This QA repository does not define or connect to a project-owned database, nor does the test suite issue SQL queries. If asked about tables, schema, keys, relations, CRUD, or database alternatives, answer: “Those are not part of our implementation. We test WebGoat through its UI/HTTP boundary; WebGoat manages its internal persistence. We have no project database to query.”

### Algorithms and logic

There is no custom machine-learning or business algorithm. The core logic is deterministic test logic: arrange the page state, perform an action, and assert the expected result. JMeter uses configured virtual users, ramp-up, and iteration counts. TestNG determines pass/fail from assertions; JMeter summarizes measurements. These are test procedures and measurement calculations, not a novel algorithm.

### Error and multiple-user handling

An assertion failure is a failed test. Setup errors (WebGoat unavailable, browser or dependency problems) may prevent a test from running. Explicit waits reduce timing issues; screenshots/logs help diagnose them. The suite starts an isolated browser per Selenium test. JMeter creates concurrent virtual users at the configured level. It does not test account creation or authenticated multi-user workflows. Jenkins sets a timeout and disables concurrent builds to avoid two pipeline runs colliding over generated output.

## 4. Technologies: what, why, where, how, trade-offs

| Technology | What it is and where/how we use it | Why chosen; advantages | Limits and alternatives |
|---|---|---|---|
| Java 21 | Programming language for Selenium page objects and tests | Familiar, strongly typed, common in QA; good tooling | More verbose than JS/Python; alternatives include JavaScript, Python, C# |
| Maven | Java build/dependency tool; `selenium-automation/pom.xml` | Reproducible dependencies and standard `clean test` workflow | Requires Java and dependency downloads; Gradle is an alternative |
| Selenium WebDriver | Browser automation API; controls Chrome | Cross-browser ecosystem, explicit waits, Java support | Browser setup and selectors need maintenance; Playwright/Cypress alternatives |
| TestNG | Java test runner; annotations, lifecycle, assertions/listeners | Organizes suite and test lifecycle | Another framework to learn; JUnit is an alternative |
| Page Object Model | Test design pattern; `pages/` contains page selectors/actions | Reduces duplication and separates page mechanics from test intent | Extra classes and abstraction; direct selectors in small tests are simpler |
| Cypress | JavaScript end-to-end browser framework; one CY01 case | Readable assertions and integrated runner | Browser/runtime constraints; Selenium or Playwright could cover the same case |
| Apache JMeter | Load/performance test tool; three `.jmx` plans | Virtual users, request timing, raw samples and dashboards | Laptop results are environment-specific; k6/Gatling/Locust are alternatives |
| ExtentReports | Java HTML reporting library | Readable outcomes and evidence links | Additional dependency; Allure or native reports are alternatives |
| Jenkins | CI automation server; root `Jenkinsfile` is Pipeline-as-Code | Repeats test stages and archives outputs | Needs a live server/agent and tool installation; GitHub Actions is an alternative |
| Docker Compose | Local container orchestration; `compose.yaml` | Repeatable local WebGoat startup and port mapping | Docker required; direct Java install is an alternative |
| HTML/CSS/JS static site | Project dashboard in `docs/` for GitHub Pages | Easy to publish project links/reports | Static only; no server/database; a documentation site generator is an alternative |
| Git/GitHub | Version control and repository hosting | History, collaboration, Pages publishing | Requires remote access/account for pushes; other Git hosts are alternatives |

How the stack connects: Maven compiles/runs Java and TestNG; TestNG invokes Selenium tests; Page Objects call WebDriver; WebDriver controls Chrome; browser requests go to WebGoat. Cypress uses Node/npm and its own browser runner. JMeter reads XML test plans and writes JTL/report output. Jenkins invokes these command-line tools and archives their files. Docker Compose runs the application under test.

## 5. Technical concepts and implementation

- **Software testing:** checking behavior against stated expectations. We use browser functional checks and HTTP load measurements.
- **Quality assurance:** planned practices to build confidence in quality. Our test cases, traceability, evidence, and repeatable pipeline support it.
- **Functional testing:** checks what a user-visible behavior does. Example: anonymous access remains on login.
- **Smoke testing:** a small set of basic checks that show whether key pages are available. The Selenium suite is a focused smoke/regression suite.
- **Regression testing:** rerunning known checks after a change to catch unintended breakage.
- **Positive/negative tests:** positive tests use valid/expected actions; negative tests check invalid or missing inputs. TC03/TC04 are negative credential cases; most current cases check unauthenticated behavior.
- **Unit/integration/system testing:** unit tests check a small code unit; integration tests check connected components; system tests exercise the whole application boundary. This repository primarily performs browser-level system checks against WebGoat; it does not add WebGoat unit tests.
- **Test case:** a named scenario with setup/actions/expected result. IDs TC01–TC06, CY01, JT01–JT03 are in the test-case documentation.
- **SUT:** System Under Test; our local WebGoat instance.
- **POM:** Page Object Model; `LoginPage` owns login locators and interactions while tests state behavior.
- **Locator:** a selector to find a DOM element, such as `By.id(...)` or CSS.
- **WebDriver:** Selenium API through which Java sends commands to the browser.
- **Explicit wait:** poll for a condition up to a timeout rather than use a fixed sleep. `BasePage.visible` and `LoginPage.isDisplayed` use waits.
- **Assertion:** a statement that fails the test if an expected condition is false.
- **Lifecycle hook:** setup/teardown method run around each test, such as TestNG `@BeforeMethod` and `@AfterMethod`.
- **Listener:** receives test-run events and adds outcomes to ExtentReports.
- **Screenshot/log:** visual and textual evidence useful for audit and troubleshooting.
- **Load/performance testing:** observes response behavior under controlled request load. A load profile is not automatically a stress, endurance, or production capacity test.
- **Virtual user/thread:** a simulated JMeter user. Ramp-up spreads starts over time; loop count controls iterations; a sample is one recorded request result.
- **Latency/response time:** time observed for a request. Throughput is completed work per unit time. Error percentage is failed samples divided by all samples.
- **CI/CD:** continuous integration/delivery practices. Here Jenkins can repeat checks and retain outputs; no deployment stage is defined.
- **Pipeline as code:** storing Jenkins stages in `Jenkinsfile` so the workflow is versioned with the project.
- **Defect:** reproducible difference between expected and actual product behavior. An automation failure can instead be a test/environment issue.
- **Severity vs priority:** impact versus urgency. The defect register currently has no confirmed product defect in tested scope.
- **RTM:** Requirements Traceability Matrix linking each requirement to tests and evidence.
- **Environment/configuration:** base URL, timeout, browser setup, and tool versions are configurable/documented, not embedded as changing values in each test.
- **Exception handling:** Java code catches/retries narrowly where WebGoat may replace a DOM element; failures still surface if the expected condition never occurs.
- **DOM:** browser's structured representation of the page. A stale element means the page replaced a node after Selenium found it; re-locating inside a wait handles this case.

How concepts connect: requirement → test case → automation action → assertion → pass/fail result → screenshot/log/report → RTM evidence. A repeated product mismatch can then be investigated and entered as a defect.

## 6. Project structure and code map

```text
compose.yaml
Jenkinsfile
selenium-automation/
  pom.xml
  testng.xml
  src/main/java/edu/stqa/
    config/      Config.java, WebDriverFactory.java
    pages/       BasePage.java, LoginPage.java, RegistrationPage.java
    utils/       ArtifactPaths.java, ExecutionLog.java, ScreenshotUtil.java
    reports/     ExtentManager.java
  src/test/java/edu/stqa/
    tests/       BaseTest.java, WebGoatSmokeTests.java
    listeners/   ExtentTestListener.java
cypress-automation/
  package.json
  cypress/e2e/login.cy.js
jmeter/
  baseline-load-test.jmx, normal-load-test.jmx, higher-load-test.jmx
reports/         generated Extent/JMeter outputs and raw results
screenshots/     curated browser evidence and manual evidence folder
logs/            execution logs
documentation/   scope, cases, RTM, defect, guides and this viva file
docs/            static GitHub Pages site and published report copies
tools/           report post-processing helper
```

### File and class responsibilities

- `compose.yaml`: describes local WebGoat service/image and loopback port mapping.
- `Jenkinsfile`: declares parameters, tool/target check, Selenium, Cypress, baseline JMeter, optional full JMeter profiles, and post-build JUnit/artifact collection.
- `pom.xml`: Maven project metadata, Java level, library dependencies and test plugin configuration.
- `testng.xml`: suite selection and listener configuration.
- `Config.java`: reads base URL and timeout settings.
- `WebDriverFactory.java`: configures and creates Chrome WebDriver.
- `BasePage.java`: shared driver, explicit wait, and common page interactions.
- `LoginPage.java`: login locators, navigation, visibility check, text entry and submit actions.
- `RegistrationPage.java`: registration page locators and form/terms checks.
- `BaseTest.java`: per-test browser setup/cleanup and screenshot/log evidence.
- `WebGoatSmokeTests.java`: the six scenario methods and assertions.
- `ExtentManager.java`: creates/configures the report instance.
- `ExtentTestListener.java`: turns TestNG events into report rows and screenshot references.
- `ArtifactPaths.java`: centralizes output file/folder locations.
- `ExecutionLog.java`: writes execution messages for troubleshooting.
- `ScreenshotUtil.java`: captures a browser screenshot and returns its path.
- `login.cy.js`: Cypress CY01 test steps and assertions.
- `package.json`: Cypress/npm scripts and dependency metadata.
- `*.jmx`: XML JMeter plans: target request, thread group, ramp-up/loop profile, and result configuration.
- `*.jtl`: generated raw JMeter samples; do not edit by hand.
- `documentation/TEST_CASES.md`, `RTM.md`, `DEFECT_REPORT.md`: QA planning, mapping, and defect tracking.
- `tools/postprocess_reports.js`: prepares report styling/copies for the published docs website.
- `docs/index.html`: static project navigation page; it does not run tests or host WebGoat.

The test suite is selected by Maven/Surefire and TestNG, not by opening a Java file directly. `WebGoatSmokeTests` calls Page Object methods; shared setup comes from `BaseTest`; reporting comes through the listener. There is no project-owned frontend/backend/database connection or custom database query.

## 7. Code and syntax viva notes

Use `documentation/CODE_WALKTHROUGH.md` for the focused code example. The key test pattern is:

```java
@Test(description = "TC04 - invalid credentials do not open the training area")
public void invalidLoginDoesNotAuthenticate() throws IOException {
    LoginPage login = new LoginPage(driver());
    login.open();
    login.enterCredentials("stqa_invalid_user", "InvalidTestPassword123!");
    Path enteredCredentials = ScreenshotUtil.capture(driver(), "invalidLoginCredentialsEntered");
    login.submit();
    Assert.assertTrue(driver().getCurrentUrl().contains("/WebGoat/login"));
}
```

- `@Test` is an annotation that tells TestNG to execute the method.
- `public` makes the method accessible to the test runner; `void` means it returns no value.
- `LoginPage login` declares a variable with a class type; `new LoginPage(...)` constructs an object.
- `driver()` supplies the browser object created in test setup.
- `.` calls a method on an object; parentheses pass arguments.
- String values are in double quotes; a comma separates method arguments.
- `Path` represents a filesystem path. `throws IOException` declares that screenshot file operations may report an I/O error.
- `Assert.assertTrue(condition)` passes when the boolean condition is true; otherwise TestNG records failure.
- The password text is a deliberately synthetic invalid test value, not a real user password. Screenshots keep password characters masked. Never put personal credentials in source, screenshots, or public reports.

General Java concepts used: variables hold references or values; classes define behavior/data; objects are class instances; method calls perform actions; `private` hides implementation details; `static final` defines a class-level constant; imports make external classes available; annotations configure framework behavior; boolean expressions drive assertions and conditions. Collections/arrays are not central to the core scenarios. The code has no meaningful custom algorithm loop; iteration is handled by TestNG/JMeter configurations. Maven and Cypress use their respective configuration/script syntax. There are no SQL/API client calls in this project.

## 8. Selenium: 10-mark focus

Selenium controls a real browser via WebDriver. TestNG supplies test discovery, setup/teardown annotations, assertions, and listener events. POM keeps selectors and page actions in page classes, so a selector change can often be corrected in one place.

| Case | Scenario | Expected result |
|---|---|---|
| TC01 | Open WebGoat root anonymously | Login page appears and URL is login route |
| TC02 | Inspect login controls | Username, password, submit controls and login title are visible |
| TC03 | Submit blank login | User remains unauthenticated on login route |
| TC04 | Submit synthetic invalid credentials | Training area does not open; login form remains |
| TC05 | Open registration | Expected fields/terms visible; consent is not accepted |
| TC06 | Directly request training start route anonymously | Redirect to login |

TC04 intentionally shows a test username before submission while keeping the password masked. The password is dummy invalid test data. Never collect or publish real credentials. The tests do not create an account or accept terms.

**How a Selenium test passes:** run the Maven command, find `BUILD SUCCESS` and six tests with zero failures/errors. Open `reports/extent/ExtentReport.html` for per-case details and screenshots. If failure occurs, inspect Surefire output, the report, screenshot, and `logs/selenium-execution.log`. Re-run after checking WebGoat availability, browser/tool setup, selector changes, and wait behavior. A test failure alone is not proof of a product defect.

## 9. Cypress: 3-mark focus

Cypress runs CY01, a separate browser check of the login page: title, username field, password field, Sign in button, and registration link. It uses JavaScript syntax, `describe` to group tests, `it` for a scenario, `cy.visit` for navigation, and chained `.should(...)` assertions. It complements Selenium with a second framework; one case is limited coverage, not duplication of the full suite.

Expected command result is `1 passing`. A failure identifies the Cypress command/assertion that did not meet the expected state. Check that WebGoat is available at the configured base URL and that dependencies/browser are installed.

## 10. JMeter: 4-mark focus

JMeter sends HTTP GET requests to `/WebGoat/login` and records each response. The three local profiles are:

| Profile | Virtual users | Ramp-up | Iterations/user | Planned samples | Purpose |
|---|---:|---:|---:|---:|---|
| Baseline | 5 | 5 s | 20 | 100 | Low-load reference |
| Normal | 20 | 20 s | 10 | 200 | Moderate concurrent traffic |
| Higher | 50 | 30 s | 10 | 500 | Higher classroom load |

Sample count = users × iterations. Ramp-up controls how quickly users start; it does not mean each request is delayed by that exact amount. JTL stores raw request samples; the HTML dashboard aggregates sample count, timings, throughput and errors. Review error percentage and percentile response times as well as averages. A single run on a laptop is not a production capacity claim. The recorded runs had 0 errors, but future outcomes depend on the environment.

Run the three `.jmx` plans one at a time using commands in `jmeter/README.md`. Use a fresh HTML output folder per run. Check the target is your local or otherwise authorized WebGoat instance, then refresh published report copies with `node tools/postprocess_reports.js` if desired. “Pass” means samples met the plan’s configured success criteria / expected HTTP response and the observed error rate is acceptable for this exercise; it does not prove unlimited capacity.

## 11. Jenkins CI/CD: 3-mark focus

The root `Jenkinsfile` uses declarative Pipeline syntax. `pipeline` is the definition; `agent any` asks Jenkins for an available agent; `parameters` allow target URL and optional complete JMeter profile selection; `options` add timestamps, a timeout, and no concurrent builds. Each `stage` groups related work. Shell (`sh`) steps check tools and target, run Maven tests, install/run Cypress, and run JMeter. The conditional full-load stage runs only when selected. `post { always { ... } }` attempts report post-processing, publishes JUnit XML, and archives artifacts even when a stage fails.

This repository contains a pipeline definition; a real run also needs Jenkins configured with an agent that has Java 21, Maven, Node/npm, Chrome, JMeter, and network access to WebGoat. `127.0.0.1` inside a Jenkins container means that container itself, so a containerized agent may need a shared Docker network and an appropriate service hostname. Do not call this “CI/CD deployment”: this file runs checks and archives results; it does not deploy software. If you have not run a Jenkins build, say exactly that.

Pipeline result: a successful build has completed stages and archived outputs; a failed/unstable build requires opening Console Output and test reports to locate the first failure. CI means repeatable integration checks; CD would involve delivery/deployment, which is not implemented here.

## 12. Installation, configuration, run commands, and live demo

### Prerequisites

Docker Desktop, Java 21, Maven, Node.js/npm, Chrome, Apache JMeter 5.6.3 or later. For the Jenkins demo, Jenkins and an agent configured with the same tools are also required. Dependencies are declared in Maven `pom.xml` and npm `package.json`/lockfile.

### Startup and test commands

From repository root:

```sh
docker compose up -d
```

Open `http://127.0.0.1:8090/WebGoat/` and confirm the login screen. Then:

```sh
mvn -f selenium-automation/pom.xml clean test
node tools/postprocess_reports.js
```

For Cypress:

```sh
cd cypress-automation
npm ci
npm run cy:run
```

If the Mac environment has `ELECTRON_RUN_AS_NODE` inherited and Cypress misbehaves, use the project-documented `env -u ELECTRON_RUN_AS_NODE npm run cy:run` command. For JMeter, use the three commands in `jmeter/README.md`, creating report output directories before running and not reusing a non-empty report directory.

### Suggested viva demonstration (about 6–8 minutes)

1. State the case-study requirement and explain WebGoat is a local intentionally vulnerable training SUT.
2. Show Docker/WebGoat login page. Explain no real credentials are required for this suite.
3. Run Selenium and point to 6 test results, one case’s assertion, Extent report, and screenshot evidence.
4. Run Cypress and show the single passing browser check.
5. Open one JMeter dashboard and explain users, ramp-up, samples, timing, and error rate. Mention the other two distinct profiles and local-only limits.
6. Open `Jenkinsfile`; walk through stages, parameters, conditional profiles and artifact archive. If a build was actually run, show the build page and artifacts; otherwise identify the Jenkinsfile as prepared pipeline code.
7. Show test cases, RTM, defect report and this guide; finish with scope, limitations and future improvements.

Expected input/output: the only invalid credentials used in TC04 are synthetic; blank fields are used in TC03; registration is inspected without accepting terms. Expected outputs are redirect/visible controls, report rows, screenshots/logs, and JMeter samples. If the target is down, start Docker Compose and check `http://127.0.0.1:8090/WebGoat/login`. Do not demonstrate on a public target without authorization.

### How to inspect pass/fail

| Tool | Passing indicator | Failure investigation |
|---|---|---|
| Selenium/TestNG | Maven `BUILD SUCCESS`, 6 tests, 0 failures/errors | Surefire output, Extent details, screenshot, log, app/browser status |
| Cypress | `1 passing` | Cypress command/assertion and runner output |
| JMeter | Expected sample count, valid responses, observed errors/timings in dashboard | JTL errors, target availability, response code, machine load |
| Jenkins | Successful build plus stage and archived artifacts | Console Output, failed stage, test XML/report, agent tool setup |

## 13. Manual testing and WebGoat: what you should do yourself

Manual testing is useful and can be done for this problem. It is best for exploratory learning, checking layout/labels, understanding redirects, and verifying a report visually. Automation is best for repeating the same assertions consistently. Manual testing takes a person’s time and can vary; automation takes setup/maintenance and only checks programmed expectations. Use both.

The manual walkthrough is in `documentation/MANUAL_WEBGOAT_WALKTHROUGH.md`. Follow this safe flow:

1. Start the local container with `docker compose up -d`; open WebGoat at port 8090.
2. Observe the login page. Record expected controls and actual page behavior.
3. Submit blank fields and record whether the user stays unauthenticated.
4. If you choose to demonstrate invalid login, enter a made-up username and a dummy invalid password only. Keep the password masked; do not use a real account. Capture screenshots that show the page and expected outcome but expose no real secret.
5. Open registration and inspect the fields/terms. Leave the consent checkbox unchecked unless you intentionally decide to continue under the training app’s terms.
6. Try the direct training start route while anonymous and record the redirect.
7. For security lessons, explore only inside your local WebGoat learning instance and follow the lesson’s instructions. These lessons teach vulnerability concepts; they are separate from the current browser smoke suite. Do not probe unrelated/public sites.
8. Save manually captured evidence in `screenshots/manual/`, with filenames that identify the scenario and a short note of expected versus actual behavior. Avoid duplicate/empty screenshots and redact sensitive data.

Why perform these steps: they help you understand the SUT before automating it and give a human-readable demonstration. Screenshots should show meaningful state/result. Never make a screenshot reveal a real password; the project deliberately keeps the password masked.

## 14. Testing types, debugging, defect management, and other cases

Current implementation is mostly functional UI smoke/regression testing plus a small HTTP load exercise. No unit tests of WebGoat internals, penetration test, accessibility audit, browser matrix, or authenticated end-to-end test is claimed. A positive test expects a valid workflow; a negative test confirms safe/rejected invalid input. Current TC03/TC04 are negative cases. TC01, TC02, TC05, TC06 and CY01 test page/anonymous access expectations.

Possible additional tests (after defining setup and expected outcomes): valid training account login/logout, wrong password for a known local test account, password mismatch, required fields, registration validation without accepting terms, keyboard-only navigation and accessibility, small/large viewport checks, supported browsers, session timeout, lesson completion, authorization boundaries in a local authorized instance, and repeated JMeter runs with p90/p95 comparisons. Keep security exercises local and authorized.

Debug method: reproduce the issue; note exact URL/input/expected/actual; inspect console or CI log; inspect screenshot and HTML/JTL output; check environment and selectors; distinguish product behavior from a stale locator, wait, browser, or dependency problem; rerun the smallest relevant check; record a defect only when a product mismatch is reproducible. A prior Selenium stale-element issue occurred when WebGoat replaced the login DOM after submission; re-locating elements during an explicit wait fixed the automation timing issue. It was not a confirmed WebGoat defect.

## 15. Common technical viva questions and direct answers

**What are the main challenges?** Getting stable selectors/waits while the page updates, making the browser/report evidence useful, and keeping generated JMeter reports reproducible. I addressed these with Page Objects, explicit waits, per-test screenshots/logs, and separate output folders.

**What did you learn?** How to organize Selenium tests with POM and TestNG, write browser assertions, use Cypress for a separate UI check, create JMeter profiles and interpret samples, preserve evidence, map requirements, and describe a Jenkins workflow.

**What was your contribution?** “I assembled the local test environment, implemented the Selenium and Cypress scenarios and JMeter plans, added reporting/evidence and QA documents, prepared the Jenkins pipeline, and documented how to run and explain the project.” Adjust this sentence to accurately describe your personal work.

**What alternatives could be used?** Playwright instead of Selenium/Cypress, JUnit instead of TestNG, Gradle instead of Maven, k6/Gatling instead of JMeter, Allure instead of Extent, GitHub Actions instead of Jenkins, direct local WebGoat installation instead of Docker. We selected the current stack because it directly matches the assignment deliverables and is widely used for teaching QA.

**How can it scale/improve?** Add a maintained test account and authenticated scenarios, run a browser matrix, improve selector resilience, move CI tools into a versioned agent image, publish immutable per-build reports, parameterize environments securely, add trend/percentile comparisons, and split tests by duration. Scale load tests only with authorization and suitable infrastructure.

**How improve security?** Keep WebGoat loopback-bound; use synthetic test data; never commit credentials; use Jenkins credentials for any future secrets; restrict authorized targets; update and pin dependencies; avoid exposing the deliberately vulnerable app to a public network.

**Can this be commercialized?** The testing practices and framework pattern are useful commercially, but this exact repository is a classroom demonstration. A commercial product would need broader requirements, maintainable test data, security controls, stable infrastructure, cross-browser coverage, monitoring, support, and licensing review.

**What are future directions?** Add functional authenticated tests, more lesson-specific checks, accessible UI checks, broader browser coverage, richer JMeter assertions/trends, build notifications, and a verified Jenkins agent/job. Keep results tied to a specific commit and environment.

## 16. Closing answer

“The project demonstrates a practical QA workflow around a safe local WebGoat training target. Selenium/TestNG with POM checks six browser scenarios; Cypress checks one login-page scenario; JMeter runs three controlled profiles; reports, screenshots, logs, a defect report and RTM preserve evidence; Jenkinsfile defines how checks can be repeated and archived. The results apply only to the tested behavior and environment. The main next step is to broaden the scenarios and demonstrate a configured Jenkins build.”

## 17. Reference documents and artifacts

- [Start-to-finish guide](START_TO_FINISH_GUIDE.md)
- [Code walkthrough](CODE_WALKTHROUGH.md)
- [Manual WebGoat walkthrough](MANUAL_WEBGOAT_WALKTHROUGH.md)
- [Test cases](TEST_CASES.md)
- [Project scope](PROJECT_SCOPE.md)
- [Jenkins pipeline guide](JENKINS_PIPELINE_GUIDE.md)
- [Traceability matrix](RTM.md)
- [Defect report](DEFECT_REPORT.md)
- [Performance results](PERFORMANCE_RESULTS.md)
- [Selenium source](../selenium-automation/src/test/java/edu/stqa/tests/WebGoatSmokeTests.java)
- [Jenkinsfile](../Jenkinsfile)

## 18. Answers to the additional question-sheet prompts

The five text attachments supplied for this preparation are identical copies of the same 18-part question list. The earlier sections answer the shared themes; this section gives direct answers for the prompts that commonly need a more specific explanation.

### Case background, existing approach, and expected outcome

**What is the background?** WebGoat is a teaching application designed to let learners explore web security weaknesses in a controlled environment. This assignment focuses on Software Testing and Quality Assurance (STQA), so the project evaluates selected application behavior and demonstrates automation/reporting tools around the training app.

**What is the existing solution and its weakness?** A person can open WebGoat and manually inspect or repeat each step. Manual work is valuable for exploration, but takes time and can be performed inconsistently. It also does not automatically create the same structured report each time. Our automation repeats a small agreed set; it does not replace human exploratory testing.

**What outcome do we expect?** For the tested version and local environment, the expected login/registration behavior is checked; the test runners show pass/fail; evidence and measurements can be reviewed; the RTM shows which assignment requirements have evidence. An outcome is scoped to the cases executed and is not a guarantee about every WebGoat feature.

### Algorithm and logic questions

**Which algorithms are used?** No custom search, sorting, prediction, or business algorithm is implemented. The main procedure is an arrange–act–assert test: establish a browser state, perform a user action, then compare actual state with an expected condition. JMeter schedules configured virtual users and records each HTTP sample.

**Step-by-step pseudocode for a browser test:**

```text
create a clean browser
open the WebGoat login page
wait until the required control is visible
perform the scenario action (for example, submit blank login)
read the resulting URL/page state
if the expected state is true, mark pass; otherwise mark fail
capture evidence, log the result, and close the browser
```

For TC04, the action uses synthetic invalid credentials. Expected result is that the training route does not open and the login form remains. The assertion is the decision point; TestNG reports its outcome.

**What is its complexity?** Complexity is not a meaningful performance claim for the WebGoat application here. If describing the test runner in terms of `n` scenarios, it performs each configured case once, so orchestration is approximately O(n) in number of cases. Each case also waits up to a configured timeout for UI conditions; actual browser/server response time dominates. For JMeter, the planned request count is users × iterations: 5×20=100, 20×10=200, 50×10=500. Memory/storage depends on browser sessions, concurrent threads and saved artifacts; we have not benchmarked the framework’s asymptotic resource use. Do not claim an algorithmic speedup over manual testing from these classroom measurements.

**What alternative algorithms could be used?** There is no competing business algorithm to replace. The same expected-state checks could be expressed using another test runner or written as API-level checks where a stable authorized API exists. For load generation, a different scheduler or tool could be used, but it would still need a defined workload and measured results.

### File-by-file code execution and syntax map

The list below covers the project’s authored executable files; generated dashboard assets and third-party JMeter dashboard libraries are outputs/dependencies, not project application logic.

| File | What executes / key syntax and behavior |
|---|---|
| `compose.yaml` | Docker Compose declaration for WebGoat; service, image, environment and port mapping describe how to start the SUT. It is configuration, not Java code. |
| `Jenkinsfile` | Declarative Pipeline blocks: `pipeline`, `agent`, `parameters`, `options`, `environment`, `stages`, `steps`, `when`, and `post`. `sh` runs shell commands; `junit` publishes XML; `archiveArtifacts` retains files. |
| `selenium-automation/pom.xml` | XML configuration: coordinates, properties, dependencies, and Maven plugins. Maven reads it to compile and run TestNG. |
| `Config.java` | Static class-level `Properties`; a static initializer loads `config.properties`; try-with-resources closes the input stream; environment variables override defaults using `getOrDefault`; `Boolean.parseBoolean` and `Integer.parseInt` convert strings. |
| `WebDriverFactory.java` | Creates `ChromeOptions`, conditionally adds headless mode, sets browser arguments, returns a new `ChromeDriver` as the `WebDriver` interface type. |
| `BasePage.java` | Abstract parent class; `protected final` members are shared by child page classes; `WebDriverWait.until(...)` evaluates an expected condition; methods return a `WebElement` or click an element. |
| `LoginPage.java` | `private static final By` locator constants; constructor passes shared settings to `super`; methods navigate, enter strings, submit and wait for visible controls. `try/catch` handles transient missing/stale DOM nodes during polling. |
| `RegistrationPage.java` | Locator constants identify fields and terms. Boolean `&&` requires all expected fields; `!isSelected()` confirms consent remains unchecked. |
| `WebGoatSmokeTests.java` | Each `@Test` method creates a page object, performs an action and uses TestNG `Assert` checks. The test description is metadata used in reports. |
| `BaseTest.java` | `@BeforeMethod` creates a fresh browser; `@AfterMethod(alwaysRun=true)` captures evidence and closes it in `finally`, including after failures. A `null` guard avoids cleanup errors if setup did not finish. |
| `ExtentManager.java` | Creates report directories, configures an `ExtentSparkReporter`, sets labels and system information, and exposes one report object. `static final` shares this suite-level object. |
| `ExtentTestListener.java` | Implements TestNG listener interfaces; callbacks record start/pass/fail/skip; result attributes associate report rows to test executions; `flush()` writes the final HTML. |
| `ArtifactPaths.java` | Resolves the repo root from an optional Java system property or current folder; `Path` APIs normalize paths instead of concatenating raw strings. |
| `ExecutionLog.java` | Uses Java’s built-in `Logger` and `FileHandler`; creates `logs/`; formats timestamped messages. |
| `ScreenshotUtil.java` | Captures PNG bytes from `TakesScreenshot`, chooses a stable scenario filename, reads/crops the image and writes it to the evidence folder. It throws `IOException` if image output fails. |
| `cypress-automation/cypress.config.js` | Loads Cypress configuration; `baseUrl` comes from `WEBGOAT_BASE_URL` or local default, `specPattern` selects tests, video is disabled, and failure screenshots are enabled. |
| `cypress-automation/cypress/e2e/login.cy.js` | JavaScript `describe` groups a suite, `it` defines a case, `cy.visit` navigates, and chained `should` assertions retry until the expected DOM state or timeout. |
| `cypress-automation/cypress/support/e2e.js` | Cypress support entry point for shared setup; currently no additional project behavior is needed there. |
| `cypress-automation/package.json` | Defines the npm package, pinned Cypress development dependency, and `cy:run`/`cy:open` commands. `npm ci` installs versions from the lockfile. |
| `selenium-automation/testng.xml` | Selects the TestNG suite/class and registers `ExtentTestListener`; `parallel=false` keeps execution sequential. |
| `selenium-automation/src/test/resources/config.properties` | Default base URL, headless browser setting and explicit wait timeout. Environment variables can override supported values in `Config.java`. |
| `jmeter/*.jmx` | XML plans describe HTTP sampler, thread group (users/ramp-up/loops), and result settings. JMeter interprets each plan; these are declarative test definitions, not Java source. |
| `tools/postprocess_reports.js` | Node script applies report readability CSS, labels JMeter profile pages, and copies generated reports/screenshots into the static `docs/` publication tree; it does not run the tests itself. |

**How do the source files call one another?** Maven/Surefire discovers TestNG tests. `WebGoatSmokeTests` extends `BaseTest`. Setup asks `WebDriverFactory` for a driver. The test creates `LoginPage`/`RegistrationPage`; those extend `BasePage`. Assertions use TestNG. `ExtentTestListener` listens to outcomes, `ExtentManager` owns report configuration, and `ScreenshotUtil`, `ExecutionLog`, and `ArtifactPaths` handle evidence. Cypress and JMeter are separate executable tracks, coordinated by a human or Jenkins pipeline.

**Which file runs first?** There is no single application `main()` method. Start WebGoat through `compose.yaml`; then run Maven, Cypress or JMeter as needed. In Jenkins, stages are executed in the order written in `Jenkinsfile`. For Selenium, Maven/Surefire starts TestNG, then TestNG invokes setup and each test method.

### Programming fundamentals, operators, and control flow

- **Variable/type:** `WebDriver driver` means the variable `driver` holds an object that implements the WebDriver interface. `String` stores text, `int` stores an integer, and `boolean` stores true/false.
- **Assignment:** `driver = WebDriverFactory.createChrome()` stores the returned browser object in the variable.
- **Method:** `open()` is a named block of behavior; a method may receive parameters and may return a value such as `boolean` or `Path`.
- **Class/object:** `LoginPage` is a class; `new LoginPage(driver())` creates an object with a browser reference.
- **Access modifiers:** `private` restricts use to the class, `protected` permits subclasses/package access, `public` exposes a method/type.
- **`static`:** member belongs to the class, not each object; used for configuration/report helpers and locator constants.
- **`final`:** reference/value cannot be reassigned after initialization; used for constants and shared references.
- **`if`:** conditionally adds headless browser option or chooses screenshot names based on test name.
- **`&&`:** logical AND; every condition must be true. `||` means OR; either condition may be true. `!` means NOT.
- **`try/catch/finally`:** attempt an operation, handle an expected exception, and always run cleanup in `finally`.
- **`return`:** returns a result to the caller and ends that method path.
- **`for`/loops:** the project’s scenario execution and JMeter loops are primarily configured by frameworks; no custom business loop is central to the test logic.
- **Arrays/collections:** not central to scenario code; Java libraries internally use collections. File paths and report data are handled through Java APIs.
- **Imports/packages:** `package edu.stqa...` names a namespace; `import` lets source use Selenium/TestNG/JDK types by short name. Maven resolves external libraries declared in `pom.xml`.
- **Exceptions:** checked `IOException` is declared/caught for file operations. Selenium exceptions can occur when a page changes; the visibility polling catches transient lookup exceptions and eventually times out if the condition never succeeds.

### Architecture and technology comparison answers

| Choice | Difference from alternative | Why this project uses it | What changes if removed/replaced |
|---|---|---|---|
| Selenium + TestNG | Java ecosystem; TestNG lifecycle/listeners differ from Cypress or JUnit | Six required Java/POM checks and reporting integration | Removing Selenium loses the six browser checks; replacing runner requires porting setup/listeners/assertions |
| Cypress | Integrated JS browser runner; this repo uses it for one independent check | Explicit rubric asks for a Cypress scenario | Removing it misses that deliverable; a different framework would not satisfy the specific rubric as written |
| JMeter | Thread-based HTTP load plans and generated dashboards | Explicit requirement for three JMeter scenarios | Removing it loses load measurement; k6/Gatling can measure load but need plan migration and may not meet exact tool requirement |
| Jenkins | Self-hosted CI server with declarative pipeline | Required CI/CD integration artifact | Pipeline could be migrated to GitHub Actions, but then Jenkins rubric requirement is not demonstrated |
| Docker Compose | Runs a local containerized target | Consistent local WebGoat setup | Without it, target installation/configuration becomes manual and less repeatable |
| ExtentReports | Custom HTML reporting for TestNG | Easy scenario-level result/evidence review | Native Surefire output remains, but linked screenshot/report UX is reduced; Allure is an alternative |
| Maven | XML build configuration and standard lifecycle | Widely used Java build, project dependencies | Gradle could build the same code, but configuration and CI commands change |

An architecture alternative is a single Playwright suite, a separate API suite, or tests in a cloud/browser grid. Those can improve speed, browser coverage or API-level precision, but would require a different implementation and do not automatically meet the specified Selenium/Cypress/JMeter/Jenkins deliverables. Removing a component reduces the corresponding coverage/evidence rather than making another component perform the same job automatically.

### Data management and API questions

**How is data stored/retrieved/updated/deleted?** Our test artifacts are files: Extent HTML, PNG, log, JTL CSV-like samples, and JMeter HTML dashboards. Test code creates or replaces selected generated report files; it does not perform application database CRUD. WebGoat owns its internal state. This repo has no database schema, database driver, SQL query, primary key, foreign key, or project-owned record relationship.

**What API calls are used?** Selenium WebDriver methods such as `get`, `findElement`, `sendKeys`, and `click` are automation API calls to control Chrome. The browser then makes normal HTTP requests to WebGoat. JMeter’s HTTP sampler performs `GET /WebGoat/login`. There is no custom REST API client in the project.

### Short answers for remaining viva prompts

**What if invalid input is entered?** TC03 submits empty fields; TC04 submits a synthetic invalid username/password. The expected state is unauthenticated, with login page available. We do not use a valid personal account.

**How is the expected output verified?** TestNG/Cypress assertions check URL, title, visibility and consent state. JMeter checks and records response samples; reviewers inspect status/error rate and timing. Jenkins reports runner output and archived evidence.

**How do you demonstrate the “algorithm”?** Pick TC04 and narrate Arrange (open login), Act (enter dummy invalid values and submit), Assert (still on login and controls visible), Evidence (screenshot/report row). There is no numeric algorithm output to visualize.

**How do you demonstrate database operations?** State that the QA project has no database operations; show the report/JTL artifacts instead. Do not invent a database demo.

**Can it work without Jenkins?** Yes, each tool can be run locally using commands in Section 12. Jenkins is required for the pipeline deliverable and centralized repeatable execution, not for the test code’s local execution.

**Can it work without Docker?** The test tools can work if a compatible WebGoat instance is running elsewhere and the base URL is configured. Docker Compose is the repeatable local startup path included here.

**Can it work without ExtentReports?** Tests still can run and TestNG/Surefire still provide results, but the configured Extent HTML view and screenshot links would be lost unless replaced.

**Can it work without JMeter?** Functional browser tests still run, but the performance-testing deliverable would be absent.

## 19. Presentation outline and spoken rehearsal

Use roughly 7 slides for a short presentation, then perform the live demo. Adjust timing to the panel’s instructions.

| Slide | Show | Suggested explanation |
|---|---|---|
| 1. Title and case | Case Study 52, project title | “This is an STQA automation framework around the OWASP WebGoat training application.” |
| 2. Problem and objectives | Repeated manual checks and rubric | “Manual checks are useful but repetitive. We automate a defined subset and preserve evidence.” |
| 3. Architecture | Diagram from Section 3 | “Docker runs the target; Selenium/Cypress drive browser checks; JMeter sends HTTP load; reports and Jenkins organize results.” |
| 4. Test design | TC01–TC06, CY01, JT01–JT03 | Explain inputs and expected behavior without claiming broader coverage. |
| 5. Implementation | POM and folder/file map | Show `WebGoatSmokeTests` delegates browser mechanics to `LoginPage`; report listener captures outcomes. |
| 6. Results and quality artifacts | Extent, one JMeter dashboard, RTM, defect register | Explain what each proves and the limitations of one local run. |
| 7. Pipeline, limits, future work | Jenkinsfile and future scope | Explain the pipeline stages and agent requirement; state exactly whether a live Jenkins build is available. |

### 60-second opening speech

“Good morning. My project is a Software Testing and Quality Assurance framework for OWASP WebGoat Case Study 52. WebGoat is an intentionally vulnerable security training application, and I run it locally as the system under test. I use Selenium with Java, TestNG and Page Object Model for six browser scenarios, Cypress for one separate browser scenario, and JMeter for three controlled HTTP load profiles. ExtentReports, screenshots, logs, a defect register and a traceability matrix preserve evidence. A Jenkinsfile defines the stages to repeat and archive these checks when Jenkins has a suitable agent. The project focuses on selected behavior and classroom-scale measurements; it is not a full security audit or a production capacity certification.”

### Final panel question: “What is the key result?”

“The key result is a repeatable, evidence-based QA demonstration that covers the assignment’s four tools. It shows how requirements become test cases, how assertions determine pass/fail, and how results can be retained. Its limitation is the size of the tested scope, so further authenticated, browser, accessibility, and performance scenarios are natural next steps.”

## 20. Checklist before the viva

- [ ] Start WebGoat and confirm the login page is reachable locally.
- [ ] Make sure Java/Maven, Node/npm, Chrome, and JMeter are available on the demo machine.
- [ ] Decide whether tests will run live or saved reports will be shown; describe which is which.
- [ ] Run the tools before the presentation if practical and inspect report timestamps/results.
- [ ] Open the Extent report, JMeter dashboard, Jenkinsfile, RTM, defect report, and screenshots in advance.
- [ ] Keep invalid credential examples synthetic and the password masked.
- [ ] Explain that the database belongs to WebGoat and is not queried by this test repository.
- [ ] Explain the difference between a test failure and a confirmed product defect.
- [ ] Do not claim a Jenkins build, latest test pass, or capacity result unless you can show its actual output.
- [ ] Close with tested scope, limitations, and a realistic next improvement.

