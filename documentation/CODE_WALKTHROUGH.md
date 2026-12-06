# Code walkthrough for presentation and viva

## The test in plain English

Example from `WebGoatSmokeTests`:

```java
@Test(description = "TC04 - invalid credentials do not open the training area")
public void invalidLoginDoesNotAuthenticate() {
    LoginPage login = new LoginPage(driver());
    login.open();
    login.signIn("stqa_invalid_user", "InvalidTestPassword123!");
    Assert.assertTrue(driver().getCurrentUrl().contains("/WebGoat/login"),
            "Invalid test-only credentials should leave the user on the login route");
    Assert.assertTrue(login.isDisplayed(), "The login form should remain available after rejection");
}
```

1. `@Test` tells TestNG this method is a test. `description` gives its human-readable test-case ID.
2. `new LoginPage(driver())` creates the page object for the current browser.
3. `login.open()` navigates to the WebGoat entry URL and waits for the username field.
4. `signIn(...)` locates the two fields, types synthetic invalid test data and clicks Sign in.
5. `Assert.assertTrue(...)` checks the expected result. If either condition is false, TestNG marks the case failed.
6. The `BaseTest` teardown captures the current page as a PNG, stores its path in the test result, and closes Chrome.
7. `ExtentTestListener` translates TestNG's result into the HTML report and links the screenshot for both passes and failures.

The password-looking text here is deliberately fake test input. It is not an account credential and must never be replaced with a personal password.

## Why the classes are separated

- `WebGoatSmokeTests` expresses **what** behavior is checked.
- `LoginPage` and `RegistrationPage` know **where** controls are and how to interact with them.
- `BasePage` contains shared wait and click behavior.
- `WebDriverFactory` creates a clean Chrome session and delegates driver matching/download to Selenium Manager.
- `Config` keeps environment choices out of test methods.
- `BaseTest` centralizes browser setup, teardown, screenshots and log messages.
- `ExtentManager` constructs the report once; `ExtentTestListener` records each TestNG outcome.

## Syntax notes

- `private static final By USERNAME = By.id(...)`: a constant locator used inside a page object.
- `driver.get(url)`: navigate Chrome to a URL.
- `visible(locator)`: wait until an element is visible, then return it.
- `.sendKeys(text)`: enter text into an input.
- `.click()`: activate a button/link.
- `@BeforeMethod` / `@AfterMethod`: TestNG lifecycle hooks that run before and after each test method.
- `@Test`: marks a TestNG test case.
- `Assert.assertTrue(condition, message)`: pass when condition is true, fail with the message otherwise.
- `pom.xml` version properties: central pins make the dependency choices visible and repeatable.

## Runtime call chain

`mvn clean test` → Maven compiler → Surefire → TestNG suite XML → listener starts report row → `BaseTest` starts Chrome → test calls Page Object → Selenium WebDriver sends commands to Chrome → assertion records pass/fail → teardown saves screenshot and closes browser → listener adds status and screenshot to Extent → suite flushes HTML report.
