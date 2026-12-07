package edu.stqa.tests;

import edu.stqa.config.WebDriverFactory;
import edu.stqa.listeners.ExtentTestListener;
import edu.stqa.utils.ExecutionLog;
import edu.stqa.utils.ScreenshotUtil;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Test lifecycle: start a clean browser, capture evidence and close it. */
public abstract class BaseTest {
    private static final Logger LOG = ExecutionLog.logger();
    private WebDriver driver;
    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        driver = WebDriverFactory.createChrome();
        LOG.info("Started a fresh Chrome session");
    }
    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        if (driver == null) return;
        try {
            Path screenshot = ScreenshotUtil.capture(driver, result.getMethod().getMethodName());
            result.setAttribute("screenshotPath", screenshot.toString());
            ExtentTestListener.attachScreenshot(result, screenshot.toString(),
                    "After scenario: " + result.getMethod().getMethodName());
            LOG.info((result.isSuccess() ? "Execution" : "Failure") + " screenshot saved: " + screenshot);
        } catch (Exception exception) {
            LOG.warning("Could not capture failure screenshot: " + exception.getMessage());
        } finally {
            driver.quit();
            LOG.info("Closed Chrome session for " + result.getMethod().getMethodName());
        }
    }
    protected WebDriver driver() { return driver; }
}
