# Presentation, project explanation and technical viva guide

## 30-second project introduction

“My case study is OWASP WebGoat, an intentionally vulnerable application made for security education. I built a quality-assurance project around its local instance. Selenium with TestNG and Page Object Model covers six repeatable browser scenarios; Cypress covers one browser scenario; JMeter provides three controlled load profiles. ExtentReports, screenshots and logs make results reviewable, while the defect report and traceability matrix connect findings to requirements. Jenkins can run these checks as a pipeline. All testing is kept on the local lab.”

## What is the problem and what does this project solve?

When a web application changes, manually repeating the same checks is slow and inconsistent. A missed login or navigation regression can affect every learner. This project makes a small set of important checks repeatable, records evidence, links tests to the assignment requirements, and provides a consistent way to rerun them after changes. It does not prove WebGoat is secure; WebGoat is deliberately vulnerable and is the system being tested.

## Case study versus project

- **Case study:** the assigned subject and problem context: OWASP WebGoat, a security-training application.
- **Project:** the QA assets built around that subject: the local runtime, automation code, performance plans, reports, evidence, documentation and CI pipeline.

## Presentation slide outline

1. **Title and allocation:** WebGoat, Case Study 52; team/student details.
2. **Application and problem:** what WebGoat is, who uses it, and why repeatable QA matters.
3. **Objective and scope:** functional UI, a Cypress check, local load profiles and evidence; emphasize authorization boundaries.
4. **Technology stack:** Java 21/Maven/Selenium/TestNG/POM; Cypress; JMeter; ExtentReports; Docker; Jenkins.
5. **Architecture and flow:** local WebGoat → test frameworks → reports/evidence → RTM/defects → Jenkins rerun.
6. **Folder structure:** show the code and artifact paths listed below.
7. **Selenium + POM:** open `LoginPage`, show a locator, an explicit wait and a TestNG assertion.
8. **Cypress and JMeter:** show CY01 and compare the 5/20/50-thread plans.
9. **Results and evidence:** show the actual Selenium result (6/6 passed), Cypress result (1/1 passed), JMeter run reports, logs and screenshots. JMeter saw 0 errors in 100, 200 and 500 requests; the observed means were 31.6 ms, 12.4 ms and 10.0 ms. State clearly that these are single-run local observations.
10. **Defects and traceability:** show the defect template and a requirement-to-test mapping.
11. **Jenkins:** run a build and explain stages, archived artifacts and optional full load profiles.
12. **Conclusion:** what is automated, manual limits, project constraints and next improvements.

## System flow in simple words

1. Docker runs the vulnerable training app on local-only ports 8090 and 9091.
2. Maven compiles Java and gives TestNG the Selenium, page and listener classes.
3. A TestNG `@BeforeMethod` starts a fresh Chrome session for each case.
4. A Page Object uses stable IDs and explicit waits to find a control and perform an action.
5. The test checks an expected result with an assertion.
6. TestNG reports pass/fail. Teardown captures a screenshot for each test before closing Chrome.
7. The listener writes test status and failure evidence into the Extent HTML report. Java logging writes execution events to `logs/`.
8. Cypress checks the login interface independently with JavaScript.
9. JMeter sends controlled concurrent HTTP requests and saves `.jtl` samples plus an HTML dashboard.
10. The RTM connects requirements to tests and artifacts. Jenkins can rerun stages and archive the outputs.

## Where the implementation lives

| Path | Purpose |
|---|---|
| `compose.yaml` | Runs the pinned WebGoat image and maps its service to loopback ports |
| `selenium-automation/pom.xml` | Java version, dependencies and Maven build/test configuration |
| `selenium-automation/testng.xml` | Suite membership and reporting listener |
| `selenium-automation/src/main/java/edu/stqa/config/` | App URL, browser mode and Chrome creation |
| `selenium-automation/src/main/java/edu/stqa/pages/` | Page Objects: locators and user-facing page actions |
| `selenium-automation/src/main/java/edu/stqa/utils/` | Artifact paths, logging and screenshots |
| `selenium-automation/src/main/java/edu/stqa/reports/` | Extent report creation |
| `selenium-automation/src/test/java/edu/stqa/tests/` | Six Selenium scenarios and browser lifecycle |
| `selenium-automation/src/test/java/edu/stqa/listeners/` | TestNG-to-Extent status mapping |
| `cypress-automation/cypress/e2e/login.cy.js` | CY01 browser test |
| `jmeter/*.jmx` | Three HTTP load plans |
| `reports/` | Generated HTML/JTL outputs |
| `screenshots/`, `logs/` | Failure screenshots and execution logs |
| `documentation/` | Test cases, defect report, RTM and this explanation |
| `Jenkinsfile` | CI stages and artifact archival |

## Concepts to explain

- **Software testing:** checking software behavior against expected results to find problems and reduce release risk.
- **Quality assurance:** planned processes and evidence that improve confidence in product quality; testing is one QA activity.
- **System under test (SUT):** the application being evaluated; here, local OWASP WebGoat.
- **Test case:** a named setup/action/expected-result check. TC01–TC06 are the Selenium cases.
- **Automation:** a program controls a browser or sends repeatable requests and compares results with expected outcomes.
- **Selenium WebDriver:** browser-control API; it sends commands to ChromeDriver, which controls Chrome.
- **Locator:** a selector that identifies a DOM element. This project prefers stable element IDs, then CSS selectors.
- **Page Object Model:** a design pattern that puts page locators/actions in page classes and keeps tests focused on intent. If the username ID changes, update `LoginPage`, not every test.
- **Explicit wait:** wait up to a known timeout for a condition, such as an element becoming visible. It handles asynchronous page loading without arbitrary long sleeps.
- **Assertion:** a condition that must be true for a test to pass; TestNG `Assert.assertTrue` compares actual behavior with expectation.
- **TestNG:** test runner and lifecycle framework; annotations, assertions, suite configuration and listeners.
- **Maven:** dependency and build manager. `pom.xml` pins libraries; `mvn clean test` compiles and runs tests.
- **Cypress:** JavaScript end-to-end browser-testing framework. It gives a second implementation of one UI scenario.
- **JMeter:** load/performance tool. A thread represents a virtual user; ramp-up spreads their start times; sample time and failures describe observed behavior.
- **Load test:** measures behavior under an expected or controlled concurrent workload. It is different from security testing and from a destructive stress test.
- **Response time:** elapsed time for a request/response sample. Average alone can hide slow outliers, so review percentiles and error rate too.
- **ExtentReports:** HTML test report populated by the TestNG listener with outcomes and links to evidence.
- **Logging:** timestamped execution messages for diagnosing what the test did; logs are not a replacement for assertions or reports.
- **Screenshot evidence:** a visual snapshot captured on failure. It helps diagnose UI state but does not independently prove the underlying cause.
- **Defect:** a reproducible mismatch between a requirement/expected result and actual behavior.
- **Severity:** impact of a defect. **Priority:** urgency/order to address it. They answer different questions.
- **RTM (Requirements Traceability Matrix):** mapping from each requirement to its test or artifact and execution evidence; helps identify untested requirements.
- **Jenkins pipeline:** versioned sequence of build/check/report steps. CI reruns checks consistently when code changes.
- **CI/CD:** continuous integration merges and validates changes frequently; continuous delivery/deployment automates preparation or release. This student project demonstrates CI, not production deployment.
- **Docker:** packages/runs the app in an isolated container so the same WebGoat version is easier to start on another machine.

## Why automate? Can it be manual?

Yes, every UI scenario can be performed manually. Manual testing is useful for exploration, accessibility judgment, usability and investigating unexpected behavior. Automation is useful when the same regression check must be repeated after changes, across many runs, or in a CI pipeline. Automation costs time to write and maintain; selectors can break, and a script only checks what it was designed to check. The project combines scripted repeatability with manual review of results and defects.

| Approach | Advantages | Trade-offs |
|---|---|---|
| Manual | Flexible, good for exploration and visual judgment, no code setup | Repetition takes time, results can vary, difficult to scale |
| Selenium/Cypress | Repeatable browser journeys, fast regression feedback, evidence can be captured | Initial setup and selector maintenance; cannot replace exploratory judgment |
| JMeter | Repeats concurrent request patterns and measures response behavior | Results depend on hardware, network and test design; does not prove production capacity |

## Viva questions and short answers

1. **What is WebGoat?** An intentionally vulnerable OWASP application used to learn web security concepts in a controlled environment.
2. **What is the objective of this project?** To create repeatable QA checks and evidence around selected WebGoat behavior, plus controlled load profiles and CI execution.
3. **What is Selenium?** A browser automation API that controls real browsers through WebDriver.
4. **What is WebDriver?** The interface Selenium uses to send browser commands and read browser state.
5. **What is POM?** A pattern that keeps page locators and actions in page classes so tests express user intent.
6. **Why use TestNG?** It organizes test methods, setup/teardown, assertions, listeners and suites.
7. **Why Maven?** It resolves versioned dependencies and offers a repeatable compile/test lifecycle.
8. **What is a locator?** A strategy for finding an element in the DOM, such as ID, CSS or XPath.
9. **Why use explicit waits?** The app may render asynchronously; wait for the needed condition instead of guessing a fixed sleep.
10. **What does an assertion do?** It compares actual behavior with expected behavior and marks a test failure when they differ.
11. **Why have one browser per test?** It reduces state leakage between scenarios and makes reruns more reliable.
12. **What is Cypress used for here?** One independent JavaScript browser check of the login interface.
13. **What is JMeter used for?** Sending a controlled number of concurrent HTTP requests and recording response behavior.
14. **What is a virtual user?** A simulated user thread that executes the configured request sequence.
15. **What is ramp-up?** The time over which JMeter starts the configured threads.
16. **What metrics matter in a load test?** Sample count, response-time percentiles, throughput and error percentage; interpret them with the test environment.
17. **Why is a load test local?** WebGoat is a vulnerable training target; local-only testing avoids affecting an unrelated system.
18. **What is ExtentReports?** A generated HTML report that summarizes test outcomes and can link failure screenshots.
19. **Why capture screenshots and logs?** Screenshots show visual state; logs record execution events and help diagnose failures.
20. **What is an RTM?** A table connecting requirements to tests and evidence so coverage is visible.
21. **Severity versus priority?** Severity is impact; priority is how urgently the team should fix the defect.
22. **What does Jenkins do?** Runs the pipeline stages in a repeatable environment and archives test artifacts.
23. **What is CI/CD?** Continuous Integration and Continuous Delivery/Deployment; this project implements CI checks, not a production release.
24. **Can manual testing replace automation?** It can execute the same scenarios, but repeated regression takes longer and is less consistent; manual exploration still complements automation.
25. **What are limitations?** Only selected paths are covered; UI changes can invalidate locators; local load results vary by laptop; test success is not a security certification.

## Demo sequence

1. Show Docker Compose and the local WebGoat login page.
2. Explain the login locators in `LoginPage` and the wait in `BasePage`.
3. Run the Selenium suite and open `reports/extent/ExtentReport.html`.
4. Show the per-test screenshots and execution log; do not manufacture a defect to create evidence.
5. Run CY01 and show its assertion output.
6. Open one JMeter plan; explain thread count, ramp-up, loop count, request and response-code assertion.
7. Show the RTM and defect report, then explain the Jenkins stages. The Jenkinsfile is authored; a configured worker is still needed to demonstrate an actual Jenkins job run.
8. State actual results and limitations from the generated artifacts; never present planned numbers as measured results.
