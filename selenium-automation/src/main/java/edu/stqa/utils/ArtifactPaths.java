package edu.stqa.utils;

import java.nio.file.Path;

/** Resolves generated artifacts to the repository root. */
public final class ArtifactPaths {
    private ArtifactPaths() { }
    public static Path projectRoot() {
        String configured = System.getProperty("stqa.projectRoot");
        if (configured != null && !configured.isBlank()) return Path.of(configured).toAbsolutePath().normalize();
        Path current = Path.of("").toAbsolutePath().normalize();
        return current.getFileName().toString().equals("selenium-automation") ? current.getParent() : current;
    }
}
