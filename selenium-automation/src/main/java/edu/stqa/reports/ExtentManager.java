package edu.stqa.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import edu.stqa.utils.ArtifactPaths;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Owns the single ExtentReports instance used for a TestNG suite. */
public final class ExtentManager {
    private static final ExtentReports REPORTS = createReports();
    private ExtentManager() { }
    private static ExtentReports createReports() {
        try {
            Path directory = ArtifactPaths.projectRoot().resolve("reports/extent");
            Files.createDirectories(directory);
            ExtentSparkReporter spark = new ExtentSparkReporter(directory.resolve("ExtentReport.html").toString());
            spark.config().setDocumentTitle("WebGoat STQA Results");
            spark.config().setReportName("Selenium and TestNG Execution");
            spark.config().setCss(Files.readString(
                    ArtifactPaths.projectRoot().resolve("reports/styles/readability.css")));
            ExtentReports reports = new ExtentReports();
            reports.attachReporter(spark);
            reports.setSystemInfo("Application", "OWASP WebGoat (local)");
            reports.setSystemInfo("Automation", "Selenium WebDriver + TestNG + POM");
            return reports;
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
    public static ExtentReports getReports() { return REPORTS; }
}
