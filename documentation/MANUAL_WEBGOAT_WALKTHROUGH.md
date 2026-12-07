# WebGoat Manual Walkthrough and Screenshot Checklist

## Why this project uses WebGoat

OWASP WebGoat is a deliberately insecure training application for learning web application security. In this STQA project, WebGoat is the **system under test**: we check that its public pages, login behavior, registration page, and anonymous-access boundary behave as expected. The six automated cases are QA smoke checks; they do not attempt to exploit WebGoat lessons or claim to fix its vulnerabilities. OWASP describes WebGoat as a guided training environment for common web application vulnerabilities ([WebGoat project](https://owasp.org/projects/webgoat), [official README](https://github.com/WebGoat/WebGoat/blob/main/README.md)).

Use the local project instance for this work. The WebGoat maintainers warn that the training app is intentionally vulnerable and recommend keeping it isolated for educational use.

## Start the local training app

From the project folder, run:

```sh
docker compose up -d
```

Open <http://127.0.0.1:8090/WebGoat/>. A redirect to the login page is expected. WebWolf is a companion service at <http://127.0.0.1:9091/WebWolf/>; these six smoke cases do not use it.

## Perform the six project checks manually

Use a private/incognito browser window if you want a clean unauthenticated session. The expected results below describe the current automation scope.

| Case | What to do | Expected result | Screenshot evidence |
|---|---|---|---|
| TC01 — app entry | Open `/WebGoat/` | An unauthenticated visitor is sent to `/WebGoat/login` | `01-login-page.png` |
| TC02 — login controls | Check the login page without entering details | Username, password, and Sign in controls are visible | `01-login-page.png` |
| TC03 — empty login | Leave both fields blank and select Sign in | The app does not open the training area; it stays on/reports the login state | `02-login-rejected.png` |
| TC04 — invalid login | Enter the test-only username `stqa_invalid_user` and dummy password `InvalidTestPassword123!`; take the “before submit” screenshot, then select Sign in | The username is visible, the password is masked, and the app rejects the credentials and remains unauthenticated | `03-invalid-credentials-entered.png`, then `02-login-rejected.png` |
| TC05 — registration form | Select the registration link; inspect fields, terms, and consent checkbox without submitting | Expected fields and terms are visible; consent remains unchecked | `04-registration-form.png` |
| TC06 — protected route | While logged out, open `/WebGoat/start.mvc` directly | WebGoat redirects to the login page | `01-login-page.png`; the test result records the protected route check |

The same login screen is reused as evidence for TC01, TC02, and TC06 because the visible page is the same. Their test descriptions and URL assertions distinguish the cases in the Extent report.

## Username and password in screenshots

TC04 uses only the dummy invalid values shown above. Its “before submit” image shows the username, while the password input displays masked dots. Do not use a real account password or expose a real password in a screenshot. The submitted password is intentionally invalid; this check should not create an account or sign in.

## If you want to explore WebGoat lessons manually

Lesson exercises are an optional learning activity separate from the six required smoke tests. From the WebGoat lesson menu, choose an introductory lesson, read the lesson text, try its prompts in this local instance, and note the feedback/progress after each submission. Capture a screenshot of the lesson prompt and its feedback if your instructor asks for lesson evidence. Keep lesson screenshots separate from the four representative smoke-test images and do not test public websites or systems without permission.

The registration smoke test only inspects the form; it does not submit it. If you need a lesson account, use a dedicated local training account and decide yourself whether to read and accept the terms. No real personal credentials are needed for this project.

## How to capture your own manual evidence

1. Show the browser address bar when it helps prove the URL/redirect.
2. Keep the relevant WebGoat fields or lesson feedback visible and crop away unrelated blank space.
3. For TC04, use the test-only values and leave the password masked in the image.
4. Name files by case, for example `TC04-invalid-login-before-submit.png`.
5. Save new manual evidence in `screenshots/manual/` so it stays separate from the automated representative images.
6. In the test-case sheet or defect record, note the case ID, expected result, actual result, and screenshot filename.

## Run the automated cases and refresh the website copies

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
mvn -f selenium-automation/pom.xml clean test
node tools/postprocess_reports.js
```

The Extent report records each test description, outcome, duration, and linked screenshot evidence. The post-processing step copies the report and screenshots into `docs/` for the GitHub Pages site. To publish the newest report and evidence, commit and push the generated `reports/` and `docs/` changes.
