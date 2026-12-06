package edu.stqa.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Saves a uniquely named PNG screenshot for a test result. */
public final class ScreenshotUtil {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private ScreenshotUtil() { }
    public static Path capture(WebDriver driver, String testName) throws IOException {
        Path folder = ArtifactPaths.projectRoot().resolve("screenshots");
        Files.createDirectories(folder);
        String safeName = testName.replaceAll("[^A-Za-z0-9._-]", "_");
        Path destination = folder.resolve(safeName + "-" + LocalDateTime.now().format(TIMESTAMP) + ".png");
        Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(), destination);
        return destination;
    }
}
