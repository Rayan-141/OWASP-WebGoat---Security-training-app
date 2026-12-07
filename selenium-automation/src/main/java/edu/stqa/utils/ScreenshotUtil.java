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
        boolean rejectedLogin = lowerName.contains("blanklogin") || lowerName.contains("invalidlogin");
        String fileName = registration ? "03-registration-form.png"
                : rejectedLogin ? "02-login-rejected.png" : "01-login-page.png";
        Path destination = folder.resolve(fileName);

        BufferedImage screenshot = ImageIO.read(new ByteArrayInputStream(
                ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)));
        if (screenshot == null) throw new IOException("Browser did not return a readable PNG screenshot");
        int maxWidth = registration ? 1120 : 640;
        int maxHeight = registration ? 680 : 420;
        int width = Math.min(maxWidth, screenshot.getWidth());
        int height = Math.min(maxHeight, screenshot.getHeight());
        BufferedImage focused = screenshot.getSubimage(0, 0, width, height);
        ImageIO.write(focused, "png", destination.toFile());
        return destination;
    }
}
