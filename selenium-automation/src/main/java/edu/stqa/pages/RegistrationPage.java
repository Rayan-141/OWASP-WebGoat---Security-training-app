package edu.stqa.pages;

import edu.stqa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for inspecting registration without accepting its terms. */
public class RegistrationPage extends BasePage {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM_PASSWORD = By.id("matchingPassword");
    private static final By TERMS_CHECKBOX = By.name("agree");
    private static final By TERMS_COPY = By.xpath("//*[contains(., 'While running this program your machine will be extremely vulnerable')]");
    public RegistrationPage(WebDriver driver) { super(driver, Config.timeoutSeconds()); }
    public void open() {
        driver.get(Config.baseUrl() + "/WebGoat/registration");
        visible(USERNAME);
    }
    public boolean hasExpectedFields() {
        return visible(USERNAME).isDisplayed() && visible(PASSWORD).isDisplayed()
                && visible(CONFIRM_PASSWORD).isDisplayed();
    }
    public boolean showsTermsWithoutAcceptingThem() {
        return visible(TERMS_COPY).isDisplayed() && !visible(TERMS_CHECKBOX).isSelected();
    }
}
