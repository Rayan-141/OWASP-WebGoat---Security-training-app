# Project Scope and Assignment Mapping

## Objective

Assess selected WebGoat training-application workflows with repeatable browser checks and small, controlled performance profiles. Keep the work understandable enough to explain in a technical viva.

## In scope

- Six Selenium/TestNG checks organized with Page Object Model.
- One Cypress browser check.
- Three JMeter load profiles against the local Docker instance.
- ExtentReports, screenshots and logs for Selenium execution.
- Defect records, requirements traceability and a Jenkins pipeline.
- Presentation and viva notes that explain the actual implementation.

## Out of scope

- Attacking any public WebGoat deployment or unrelated website.
- Treating a load-test result from a laptop as a production capacity guarantee.
- Claiming a defect before reproducing it and recording evidence.

## Initial environment observations

- WebGoat is running in Docker as version 2026.5, pinned by image digest in `compose.yaml`.
- Host ports 8090 (WebGoat) and 9091 (WebWolf) are bound to `127.0.0.1`.
- Host port 8080 was already used by Jenkins, so the project does not replace it.
- The login page contains username and password fields with IDs `exampleInputEmail1` and `exampleInputPassword1` and a `Sign in` button.
- The assignment recommends Java 21, Maven, Selenium WebDriver 4, TestNG and POM.

## Acceptance checklist

- [x] Six meaningful Selenium cases run and are reported (6/6 passed).
- [x] One Cypress scenario runs against local WebGoat (1/1 passed).
- [x] Three JMeter plans produce result files and summary reports (100, 200, 500 samples; zero errors per run).
- [x] Extent report contains test results and screenshot evidence links.
- [x] Screenshots and logs are created for each Selenium test.
- [x] Defect report and RTM map requirements to evidence.
- [x] Jenkins pipeline is authored; job execution requires a configured worker.
- [x] Presentation and viva guide explain code, decisions, results and limits.
