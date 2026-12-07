package edu.stqa.listeners;

import com.aventstack.extentreports.ExtentTest;
import edu.stqa.reports.ExtentManager;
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
        ExtentTest test = testFor(result).pass("Test passed");
        Object screenshot = result.getAttribute("screenshotPath");
        if (screenshot != null) test.addScreenCaptureFromPath(screenshot.toString());
    }
    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = testFor(result).fail(result.getThrowable());
        Object screenshot = result.getAttribute("screenshotPath");
        if (screenshot != null) test.addScreenCaptureFromPath(screenshot.toString());
    }
    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = testFor(result).skip("Test skipped");
        if (result.getThrowable() != null) test.info("Skip reason: " + result.getThrowable().getMessage());
    }
    @Override
    public void onFinish(ISuite suite) { ExtentManager.getReports().flush(); }
    private ExtentTest testFor(ITestResult result) {
        Object existing = result.getAttribute(EXTENT_TEST);
        return existing instanceof ExtentTest test ? test
                : ExtentManager.getReports().createTest(result.getMethod().getMethodName());
    }
}
