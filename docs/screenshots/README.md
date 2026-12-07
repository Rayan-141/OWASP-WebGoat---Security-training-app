# Selenium screenshot evidence

These cropped images show the distinct UI states covered by the Selenium smoke tests. They overwrite the previous image on each test run, so rerunning the suite does not accumulate identical timestamped screenshots.

| Evidence image | Test cases represented | What it demonstrates |
|---|---|---|
| `01-login-page.png` | TC01, TC02, TC06 | Login page, visible controls, and redirect to login for an anonymous user |
| `02-login-rejected.png` | TC03, TC04 after submit | Empty or invalid credentials are rejected |
| `03-invalid-credentials-entered.png` | TC04 before submit | Test username is visible and the password field remains masked |
| `04-registration-form.png` | TC05 | Registration fields and terms are visible; consent remains unchecked |

These are focused views of the local OWASP WebGoat training app. The latest Extent report links the images from the related test results; each new Selenium run refreshes them. The account values are dummy invalid test values, never personal credentials.
