package edu.stqa.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Creates one isolated Chrome browser per test. Selenium Manager resolves the driver. */
public final class WebDriverFactory {
    private WebDriverFactory() { }
    public static WebDriver createChrome() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) options.addArguments("--headless=new");
        options.addArguments("--window-size=1440,1000", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }
}
