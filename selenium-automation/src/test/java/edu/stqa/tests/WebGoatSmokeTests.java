package edu.stqa.tests;

import edu.stqa.config.Config;
import edu.stqa.listeners.ExtentTestListener;
import edu.stqa.pages.LoginPage;
import edu.stqa.pages.RegistrationPage;
import edu.stqa.utils.ScreenshotUtil;
import java.io.IOException;
import java.nio.file.Path;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.Test;

/** Six stable public-page and unauthenticated-access scenarios for local WebGoat. */
public class WebGoatSmokeTests extends BaseTest {
    @Test(description = "TC01 - opening WebGoat routes an anonymous user to login")
    public void appEntryShowsLoginPage() {
        LoginPage login = new LoginPage(driver());
        login.open();
        Assert.assertTrue(login.isDisplayed(), "The login form should be visible at app entry");
        Assert.assertTrue(login.currentUrl().contains("/WebGoat/login"), "Anonymous user should land on login");
    }

    @Test(description = "TC02 - login page exposes username, password and sign-in controls")
    public void loginControlsAreVisible() {
        LoginPage login = new LoginPage(driver());
        login.open();
        Assert.assertTrue(login.isDisplayed(), "Username and password controls should be visible");
        Assert.assertTrue(driver().getTitle().contains("Login"), "The browser title should identify the login page");
        Assert.assertTrue(driver().findElement(By.cssSelector("button[type='submit']")).isDisplayed());
    }

    @Test(description = "TC03 - blank credentials do not authenticate a user")
    public void blankLoginDoesNotAuthenticate() {
        LoginPage login = new LoginPage(driver());
        login.open();
        driver().findElement(By.cssSelector("button[type='submit']")).click();
        Assert.assertTrue(driver().getCurrentUrl().contains("/WebGoat/login"),
                "An empty login submission should remain unauthenticated");
    }

    @Test(description = "TC04 - invalid credentials do not open the training area")
    public void invalidLoginDoesNotAuthenticate() throws IOException {
        LoginPage login = new LoginPage(driver());
        login.open();
        login.enterCredentials("stqa_invalid_user", "InvalidTestPassword123!");
        Path enteredCredentials = ScreenshotUtil.capture(driver(), "invalidLoginCredentialsEntered");
        ITestResult result = Reporter.getCurrentTestResult();
        ExtentTestListener.attachScreenshot(result, enteredCredentials.toString(),
                "Before submit: test username visible; password remains masked");
        login.submit();
        Assert.assertTrue(driver().getCurrentUrl().contains("/WebGoat/login"),
                "Invalid test-only credentials should leave the user on the login route");
        Assert.assertTrue(login.isDisplayed(), "The login form should remain available after rejection");
    }

    @Test(description = "TC05 - registration page presents expected fields and terms")
    public void registrationFormIsAvailableWithoutAcceptingTerms() {
        LoginPage login = new LoginPage(driver());
        login.open();
        login.openRegistration();
        RegistrationPage registration = new RegistrationPage(driver());
        Assert.assertTrue(registration.hasExpectedFields(), "Registration should show username and password fields");
        Assert.assertTrue(registration.showsTermsWithoutAcceptingThem(),
                "Terms should be visible and the consent checkbox should remain unchecked");
    }

    @Test(description = "TC06 - direct access to the training start route requires login")
    public void anonymousUserCannotOpenTrainingStartRoute() {
        driver().get(Config.baseUrl() + "/WebGoat/start.mvc");
        Assert.assertTrue(driver().getCurrentUrl().contains("/WebGoat/login"),
                "An anonymous user should be redirected to login before entering the training area");
    }
}
