package edu.stqa.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Saves focused, repeatable evidence images instead of timestamped duplicates. */
public final class ScreenshotUtil {
    private ScreenshotUtil() { }
    public static Path capture(WebDriver driver, String testName) throws IOException {
        Path folder = ArtifactPaths.projectRoot().resolve("screenshots");
        Files.createDirectories(folder);
        String lowerName = testName.toLowerCase();
        boolean registration = lowerName.contains("registration");
        boolean credentialsEntered = lowerName.contains("invalidlogincredentialsentered");
        boolean rejectedLogin = lowerName.contains("blanklogin") || lowerName.contains("invalidlogin");
        boolean loginPage = lowerName.contains("appentryshowsloginpage")
                || lowerName.contains("logincontrolsarevisible")
                || lowerName.contains("anonymoususercannotopentrainingstartroute");
        String safeName = testName.replaceAll("[^A-Za-z0-9._-]", "_");
        String fileName = registration ? "04-registration-form.png"
                : credentialsEntered ? "03-invalid-credentials-entered.png"
                : rejectedLogin ? "02-login-rejected.png"
                : loginPage ? "01-login-page.png" : safeName + ".png";
        Path destination = folder.resolve(fileName);

        BufferedImage screenshot = ImageIO.read(new ByteArrayInputStream(
                ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)));
        if (screenshot == null) throw new IOException("Browser did not return a readable PNG screenshot");
        int maxWidth = registration ? 1050 : loginPage || rejectedLogin || credentialsEntered ? 500 : screenshot.getWidth();
        int maxHeight = registration ? 660 : loginPage || rejectedLogin || credentialsEntered ? 370 : screenshot.getHeight();
        int width = Math.min(maxWidth, screenshot.getWidth());
        int height = Math.min(maxHeight, screenshot.getHeight());
        BufferedImage focused = screenshot.getSubimage(0, 0, width, height);
        ImageIO.write(focused, "png", destination.toFile());
        return destination;
    }
}
