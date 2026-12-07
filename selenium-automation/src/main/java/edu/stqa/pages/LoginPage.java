package edu.stqa.pages;

import edu.stqa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;

/** Page Object for WebGoat's unauthenticated login page. */
public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("exampleInputEmail1");
    private static final By PASSWORD = By.id("exampleInputPassword1");
    private static final By SIGN_IN = By.cssSelector("form[action='/WebGoat/login'] button[type='submit']");
    private static final By REGISTER_LINK = By.cssSelector("a[href='/WebGoat/registration']");
    public LoginPage(WebDriver driver) { super(driver, Config.timeoutSeconds()); }
    public void open() {
        driver.get(Config.baseUrl() + "/WebGoat/");
        visible(USERNAME);
    }
    public boolean isDisplayed() {
        // WebGoat can replace the form after a rejected login. Re-locate on each
        // poll so a just-replaced DOM node does not make this check flaky.
        return wait.until(d -> {
            try {
                return d.findElement(USERNAME).isDisplayed()
                        && d.findElement(PASSWORD).isDisplayed();
            } catch (NoSuchElementException | StaleElementReferenceException ignored) {
                return false;
            }
        });
    }
    public void signIn(String username, String password) {
        enterCredentials(username, password);
        submit();
    }
    public void enterCredentials(String username, String password) {
        visible(USERNAME).sendKeys(username);
        visible(PASSWORD).sendKeys(password);
    }
    public void submit() {
        click(SIGN_IN);
    }
    public void openRegistration() { click(REGISTER_LINK); }
    public String currentUrl() { return driver.getCurrentUrl(); }
}
