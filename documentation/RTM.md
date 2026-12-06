# Requirements Traceability Matrix

| Requirement | Deliverable | Test / artifact | Execution evidence | Status |
|---|---|---|---|---|
| R1: POM framework and six Selenium scenarios | Selenium + TestNG | TC01–TC06 in `selenium-automation/src/test/java/edu/stqa/tests/WebGoatSmokeTests.java` | Extent report, logs, screenshots | Passed: 6/6 on local WebGoat after rerun |
| R2: One Cypress scenario | Cypress | CY01 in `cypress-automation/cypress/e2e/login.cy.js` | Cypress run output | Passed: 1/1 in Chrome |
| R3: Three JMeter load scenarios | JMeter | JT01–JT03 in `jmeter/*.jmx` | JTL and HTML summaries | Passed: 100/100, 200/200 and 500/500 requests; 0 errors in each run |
| R4: Extent report | Selenium reporting | `ExtentManager` + `ExtentTestListener` | `reports/extent/ExtentReport.html` | Generated from the six-test run |
| R5: Screenshots and logging | Evidence | `ScreenshotUtil`, `ExecutionLog` | `screenshots/`, `logs/selenium-execution.log` | One screenshot per test and execution log generated on final run |
| R6: Defect report | QA documentation | `documentation/DEFECT_REPORT.md` | Reproduced product defect evidence, if any | No confirmed WebGoat defect observed in executed scope |
| R7: Traceability matrix | QA documentation | This file | Links each requirement to test/artifact | Implemented |
| R8: Jenkins pipeline | CI | `Jenkinsfile` | Jenkins build result and archived artifacts | Pipeline file implemented; job execution still needs Jenkins agent/tool configuration |
