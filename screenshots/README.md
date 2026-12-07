# Selenium screenshot evidence

These cropped images show the distinct UI states covered by the Selenium smoke tests. They overwrite the previous image on each test run, so rerunning the suite does not accumulate identical timestamped screenshots.

| Evidence image | Test cases represented | What it demonstrates |
|---|---|---|
| `01-login-page.png` | TC01, TC02, TC06 | Login page, visible controls, and redirect to login for an anonymous user |
| `02-login-rejected.png` | TC03, TC04 | Empty and invalid credentials remain unauthenticated |
| `03-registration-form.png` | TC05 | Registration fields and terms are visible; consent remains unchecked |

These are focused views of the local OWASP WebGoat training app. On the next Selenium run, the Extent report will link these images from the related test results.
