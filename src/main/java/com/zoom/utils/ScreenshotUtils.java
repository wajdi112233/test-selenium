package com.zoom.utils;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Capture d'écran (PNG) et trace d'exception (TXT) pour les tests en échec. */
public final class ScreenshotUtils {

    public static final Path SCREENSHOT_DIR = Paths.get("reports", "screenshots");
    public static final Path ERROR_DIR = Paths.get("reports", "errors");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() { }

    /** @return chemin absolu du PNG, ou null si la capture a échoué. */
    public static String takeScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = SCREENSHOT_DIR.resolve(testName + "_" + LocalDateTime.now().format(TS) + ".png");
            Files.copy(src.toPath(), dest);
            return dest.toAbsolutePath().toString();
        } catch (IOException | RuntimeException e) {
            System.err.println("Capture d'écran impossible : " + e.getMessage());
            return null;
        }
    }

    /** @return chemin absolu du TXT contenant la stack trace. */
    public static String writeStackTrace(String testName, Throwable error) {
        try {
            Files.createDirectories(ERROR_DIR);
            Path dest = ERROR_DIR.resolve(testName + "_" + LocalDateTime.now().format(TS) + ".txt");
            StringWriter sw = new StringWriter();
            error.printStackTrace(new PrintWriter(sw));
            Files.writeString(dest, "Test : " + testName + System.lineSeparator() + sw, StandardCharsets.UTF_8);
            return dest.toAbsolutePath().toString();
        } catch (IOException e) {
            System.err.println("Écriture de la trace impossible : " + e.getMessage());
            return null;
        }
    }
}
