# Jenkins Pipeline: Simple Setup and Explanation

## What this pipeline does

The [`Jenkinsfile`](../Jenkinsfile) is the project's automation recipe. Jenkins checks out this repository, checks its tools and WebGoat connection, runs Selenium and Cypress browser tests, runs a JMeter baseline profile, then saves test results and reports as build artifacts. An optional parameter runs the two larger JMeter profiles as well.

This project does not create or change Jenkins accounts. The pipeline file is in GitHub, but Jenkins must have a Pipeline job configured to read it and an agent with the required tools before a build can run.

## Requirements on the Jenkins agent

- Java 21 and Maven
- Node.js and npm
- Chrome/Chromium compatible with the Cypress and Selenium setup
- Apache JMeter 5.6.3 or newer
- `curl`
- Network access from the Jenkins agent to the WebGoat URL

The agent is the computer or container that executes the steps. `http://127.0.0.1:8090` means the agent's own loopback interface. If Jenkins runs in a container separate from WebGoat, use a URL reachable from that agent, such as a shared Docker network hostname. Do not point test traffic at a public system unless you have explicit permission.

## One-time Jenkins job setup

1. Open the Jenkins dashboard and choose **New Item**.
2. Enter `WebGoat-STQA-Pipeline`, choose **Pipeline**, then select **OK**.
3. Under **Pipeline**, choose **Pipeline script from SCM**.
4. Set **SCM** to **Git** and enter this repository URL: `https://github.com/Rayan-141/OWASP-WebGoat---Security-training-app.git`.
5. Set the branch to `*/main` and **Script Path** to `Jenkinsfile`.
6. Save, open the job, and select **Build with Parameters** (or **Build Now** if parameters have not loaded yet).
7. For a local WebGoat reachable at the agent, keep `WEBGOAT_BASE_URL` as `http://127.0.0.1:8090`. Otherwise enter the agent-reachable base URL. Leave `RUN_ALL_JMETER_PROFILES` unchecked for a quick first run.
8. Open the build and select **Console Output** to watch each stage.

The Jenkins controller's login is independent of the hosted Jenkins site. This guide assumes you are already able to open the local Jenkins dashboard.

## What each stage means

| Jenkins stage | What it checks or runs | Expected evidence |
|---|---|---|
| Check tools and target | Confirms Java, Maven, Node/npm and an HTTP response from WebGoat | Successful version output and target check in Console Output |
| Selenium + TestNG + ExtentReports | Runs the six Java browser scenarios through Maven | TestNG XML, screenshots, logs and `reports/extent/ExtentReport.html` |
| Cypress | Installs locked npm dependencies and runs the Cypress scenario | Cypress output and any captured screenshots |
| JMeter baseline | Runs the small baseline load plan and creates its HTML dashboard | `reports/jmeter/results/baseline.jtl` and `reports/jmeter/html/baseline/` |
| JMeter full profiles | Optional normal and higher load plans, controlled by `RUN_ALL_JMETER_PROFILES` | JTL files and HTML dashboards for normal and higher profiles |

The `post { always { ... } }` section prepares readable report pages, refreshes their `docs/reports/` website copies, publishes Selenium test results, and archives reports, screenshots and logs even when a stage fails. **Build Artifacts** contains files from that particular build. Each build's Selenium report is generated from the tests that ran in that build; adding a described TestNG test automatically adds it to later reports. The reports shown on the public project website update when the generated report changes are committed and pushed to GitHub.

## Pass, failure and troubleshooting

- **Blue/green success:** all required stages finished successfully. Open **Test Result** and **Build Artifacts** to inspect details.
- **Red failure:** open **Console Output**, find the first stage with a nonzero exit code, and fix that root cause. Later stages may be skipped after a failure.
- **Tool command not found:** install that tool on the Jenkins agent and ensure it is on `PATH`.
- **WebGoat target check fails:** start WebGoat and verify the URL from the agent itself. A URL that works in your Mac browser may not work inside a Jenkins container.
- **Browser test cannot start:** confirm Chrome/Chromium is installed and that the Jenkins agent can run it in headless mode.
- **JMeter output directory error:** ensure the agent can write to the workspace and that no previous report process is still using the output folder.
- **Tests pass but report is missing:** inspect the post-build archive step and the agent workspace paths.

Do not treat a successful pipeline as a security certification or a production load capacity result. The JMeter plans are small educational runs against an authorized training target.

## How the pipeline works in one line

**GitHub source → Jenkins checkout → tools/target check → UI tests → load test → archived results.**

The pipeline definition is version-controlled as code, so changes to the build process can be reviewed with the same Git history as changes to the tests.
