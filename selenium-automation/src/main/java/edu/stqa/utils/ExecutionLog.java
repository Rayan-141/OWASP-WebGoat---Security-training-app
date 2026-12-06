package edu.stqa.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Small JDK logger that writes execution details to logs/. */
public final class ExecutionLog {
    private static final Logger LOGGER = Logger.getLogger("WebGoatSTQA");
    static {
        try {
            Path directory = ArtifactPaths.projectRoot().resolve("logs");
            Files.createDirectories(directory);
            FileHandler handler = new FileHandler(directory.resolve("selenium-execution.log").toString(), true);
            handler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(handler);
            LOGGER.setUseParentHandlers(false);
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
    private ExecutionLog() { }
    public static Logger logger() { return LOGGER; }
}
