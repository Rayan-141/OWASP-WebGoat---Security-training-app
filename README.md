# WebGoat STQA Project

**Project:** WebGoat Quality Assurance & Automation Framework  
**Case study:** 52 — OWASP WebGoat, Security Training Application  
**Purpose:** demonstrate functional UI automation, a Cypress scenario, JMeter load plans, reporting, evidence, QA documents and a Jenkins pipeline.

**Project website:** [Open the STQA project dashboard](https://rayan-141.github.io/OWASP-WebGoat---Security-training-app/) (available after GitHub Pages is enabled for this repository). The site includes a Jenkins pipeline walkthrough and the committed HTML reports.

## What the assignment requires

1. Six Selenium scenarios using Page Object Model (POM).
2. One Cypress scenario.
3. Three JMeter load-test scenarios.
4. Extent HTML reports.
5. Screenshots and execution logs.
6. A defect report.
7. A requirements traceability matrix (RTM).
8. A Jenkins pipeline.

## Run the local application

Docker Desktop must be running. Start WebGoat from this project directory:

```sh
docker compose up -d
```

Open WebGoat at <http://127.0.0.1:8090/WebGoat/>. WebWolf is available at <http://127.0.0.1:9091/WebWolf/>. The ports are bound to loopback so the intentionally vulnerable training application is not exposed on the network. Port 8080 belongs to an existing Jenkins container, so WebGoat uses host port 8090.

Stop it and preserve its local data with:

```sh
docker compose stop
```

Start it again with `docker compose start`. Removing the container also removes its in-container training data.

The WebGoat image is pinned by digest to the image inspected for this project (WebGoat 2026.5). The upstream image health check expects `curl`, which is absent in the image; Compose disables that misleading check. Verify availability from the Mac with:

```sh
curl -I http://127.0.0.1:8090/WebGoat/
```

An HTTP redirect to the login page is a normal response.

## Run the complete project with one command

For the full local demonstration, including WebGoat startup, all six Selenium cases, the Cypress case, all three JMeter profiles, and report refresh, run this once from the project folder:

```sh
./run-project.sh
```

The launcher checks/starts Docker Desktop on macOS, waits for WebGoat, runs the test groups, keeps old raw JMeter result files in a local archive, regenerates the dashboards, and prints report locations. It requires Java 21, Maven, Node/npm, Chrome, and JMeter. Keep WebGoat local; the higher profile creates 50 virtual users. Jenkins remains the CI version and requires a configured Jenkins agent/job.

## Technology plan

| Tool | Role |
|---|---|
| Java 21 | Selenium automation language (recommended in the assignment PDF) |
| Maven | Java dependencies and build lifecycle |
| Selenium WebDriver | Browser automation for six UI scenarios |
| TestNG | Test organization, assertions and lifecycle hooks |
| Page Object Model | Keep page locators and browser actions out of test intent |
| Cypress | One JavaScript browser scenario |
| Apache JMeter | Three controlled load profiles against the local app |
| ExtentReports | Readable HTML results for Selenium execution |
| Jenkins | Repeatable CI pipeline |
| Docker Compose | Local WebGoat runtime |

## Run the automation

Use Java 21 for Maven. On this Apple Silicon Mac, Homebrew installed Java 21 without changing the system-wide Java default:

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
mvn -f selenium-automation/pom.xml clean test
node tools/postprocess_reports.js
```

The six Selenium tests create a fresh headless Chrome session per scenario. Each run replaces the Extent report with the latest results, including the test scenario description, pass/fail/skip outcome, timing, and screenshot evidence. Add another TestNG `@Test` method with a description and it will be included automatically. The report is written to `reports/extent/ExtentReport.html`; the screenshots folder keeps four focused, cropped evidence states (login, entered dummy username with masked password, rejected login, and registration) instead of timestamped duplicates. Execution messages go to `logs/selenium-execution.log`. The post-processing command applies readable styling and refreshes the report and screenshot copies used by the project website.

Run Cypress (the project script selects Chrome):

```sh
cd cypress-automation
npm ci
env -u ELECTRON_RUN_AS_NODE npm run cy:run
```

The `env -u` only clears an inherited setting for that Cypress command; it does not edit shell configuration. If that variable is not set on another machine, `npm run cy:run` is sufficient.

JMeter commands and interpretation guidance are in [`jmeter/README.md`](jmeter/README.md). After generating fresh dashboards, run `node tools/postprocess_reports.js` to enlarge the dashboard text and refresh the website copies. Each JMeter dashboard then reflects the newest JTL results for that profile. Actual measurements from the first run are in [`documentation/PERFORMANCE_RESULTS.md`](documentation/PERFORMANCE_RESULTS.md).

## Presentation and viva materials

- [`WebGoat-Case-52-Presentation.pptx`](outputs/webgoat-case52/WebGoat-Case-52-Presentation.pptx) — presentation-ready overview and measured results.
- [`Test-Cases.xlsx`](outputs/webgoat-case52/Test-Cases.xlsx) — six Selenium, one Cypress and three JMeter cases with evidence paths.
- [`Traceability-and-Results.xlsx`](outputs/webgoat-case52/Traceability-and-Results.xlsx) — requirements mapped to tests and run results.
- [`Defect-Report.xlsx`](outputs/webgoat-case52/Defect-Report.xlsx) — defect register; no confirmed product defect was observed in the executed scope.
- [`PRESENTATION_AND_VIVA.md`](documentation/PRESENTATION_AND_VIVA.md) — detailed concepts, architecture, code locations, test flow, demo steps and 25 viva answers.
- [`VIVA_PREPARATION_COMPLETE.md`](documentation/VIVA_PREPARATION_COMPLETE.md) — complete answers to the provided viva question sheet, mapped to the actual implementation and evaluation marks.
- [`CODE_WALKTHROUGH.md`](documentation/CODE_WALKTHROUGH.md) — beginner-level walkthrough of a Selenium test and the POM code.
- [`START_TO_FINISH_GUIDE.md`](documentation/START_TO_FINISH_GUIDE.md) — simple run commands, live demo order, pass/fail interpretation, test case explanations, file map, and plain-language terms.
- [`MANUAL_WEBGOAT_WALKTHROUGH.md`](documentation/MANUAL_WEBGOAT_WALKTHROUGH.md) — why WebGoat is the target, step-by-step manual checks, expected results, safe dummy-credential screenshot guidance, and optional lesson exploration.

## Jenkins prerequisites

The Jenkins agent needs Java 21, Maven, Node.js/npm, Chrome and JMeter 5.6.3+ on its PATH. It must be able to reach the `WEBGOAT_BASE_URL` parameter; a containerized agent may need to share a Docker network with WebGoat. The higher JMeter profiles are optional in Jenkins because they use more local resources.

See [`JENKINS_PIPELINE_GUIDE.md`](documentation/JENKINS_PIPELINE_GUIDE.md) for the beginner step-by-step setup, stage explanations, parameters, build result interpretation and troubleshooting. The pipeline source is [`Jenkinsfile`](Jenkinsfile). It is ready to be selected by a Jenkins Pipeline job; login and job creation are separate from this repository.

## Important test boundary

WebGoat is intentionally vulnerable. Keep UI, security-learning and load traffic on this local instance or another explicitly authorized instance. The JMeter profiles must stay small and local; these are class-project demonstrations, not capacity claims about production WebGoat.

## Project layout

```text
selenium-automation/  Java, Maven, Selenium, TestNG, POM and ExtentReports
cypress-automation/   One Cypress end-to-end scenario
jmeter/               Three JMeter test plans and run instructions
documentation/        Test plan, test cases, defect report, RTM and viva notes
reports/              Generated HTML and JMeter reports
screenshots/          Test execution evidence
logs/                 Test execution logs
compose.yaml          Local WebGoat service
Jenkinsfile           CI pipeline and optional full load profiles
```

The scenarios and selectors will be based on the installed WebGoat UI, not guessed from an older demo. Account-specific values will be kept out of source control.
