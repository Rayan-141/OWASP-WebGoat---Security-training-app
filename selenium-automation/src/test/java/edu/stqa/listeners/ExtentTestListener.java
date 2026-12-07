package edu.stqa.listeners;

import com.aventstack.extentreports.ExtentTest;
import edu.stqa.reports.ExtentManager;
import edu.stqa.utils.ArtifactPaths;
import java.nio.file.Path;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Converts TestNG outcomes into pass/fail/skip rows in the Extent HTML report. */
public class ExtentTestListener implements ITestListener, ISuiteListener {
    private static final String EXTENT_TEST = "extentTest";
    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentManager.getReports().createTest(result.getMethod().getMethodName());
        String description = result.getMethod().getDescription();
        if (description != null && !description.isBlank()) test.info("Scenario: " + description);
        test.info("Test class: " + result.getTestClass().getName());
        result.setAttribute(EXTENT_TEST, test);
    }
    @Override
    public void onTestSuccess(ITestResult result) {
        testFor(result).pass("Test passed");
    }
    @Override
    public void onTestFailure(ITestResult result) {
        testFor(result).fail(result.getThrowable());
    }
    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = testFor(result).skip("Test skipped");
        if (result.getThrowable() != null) test.info("Skip reason: " + result.getThrowable().getMessage());
    }
    @Override
    public void onFinish(ISuite suite) { ExtentManager.getReports().flush(); }

    public static void attachScreenshot(ITestResult result, String screenshotPath) {
        attachScreenshot(result, screenshotPath, Path.of(screenshotPath).getFileName().toString());
    }

    public static void attachScreenshot(ITestResult result, String screenshotPath, String caption) {
        Path projectRoot = ArtifactPaths.projectRoot();
        Path screenshot = Path.of(screenshotPath).toAbsolutePath().normalize();
        String relativeFromReport = "../../" + projectRoot.relativize(screenshot)
                .toString().replace('\\', '/');
        testFor(result).addScreenCaptureFromPath(relativeFromReport, caption);
    }

    private static ExtentTest testFor(ITestResult result) {
        Object existing = result.getAttribute(EXTENT_TEST);
        return existing instanceof ExtentTest test ? test
                : ExtentManager.getReports().createTest(result.getMethod().getMethodName());
    }
}
