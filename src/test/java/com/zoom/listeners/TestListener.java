package com.zoom.listeners;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.zoom.base.BaseTest;
import com.zoom.utils.ScreenshotUtils;

/**
 * Génère le rapport HTML (reports/rapport-execution.html : Passed / Failed / Skipped)
 * et, pour chaque échec, une capture PNG + la trace d'exception TXT.
 */
public class TestListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private static synchronized ExtentReports extent() {
        if (extent == null) {
            try {
                Files.createDirectories(Paths.get("reports"));
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/rapport-execution.html");
            spark.config().setDocumentTitle("Rapport d'exécution - zoom.com.tn");
            spark.config().setReportName("Tests fonctionnels Selenium + TestNG");
            spark.config().setTheme(Theme.STANDARD);
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Site testé", "https://zoom.com.tn/");
            extent.setSystemInfo("Navigateur", System.getProperty("browser", "chrome"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }

    @Override
    public void onTestStart(ITestResult result) {
        String desc = result.getMethod().getDescription();
        String name = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            name += " " + java.util.Arrays.toString(params);
        }
        CURRENT.set(extent().createTest(name, desc));
        System.out.println(">>> DEMARRAGE : " + name + (desc == null ? "" : " - " + desc));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        CURRENT.get().log(Status.PASS, "Test réussi");
        System.out.println("    PASSED : " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest t = CURRENT.get();
        String name = result.getMethod().getMethodName();
        System.out.println("    FAILED : " + name + " -> " + result.getThrowable());
        Throwable err = result.getThrowable();

        String trace = ScreenshotUtils.writeStackTrace(name, err);
        t.log(Status.FAIL, "<pre>" + escape(String.valueOf(err)) + "</pre>");
        if (trace != null) {
            t.log(Status.INFO, "Trace d'exception : " + trace);
        }

        Object instance = result.getInstance();
        if (instance instanceof BaseTest) {
            String png = ScreenshotUtils.takeScreenshot(((BaseTest) instance).getDriver(), name);
            if (png != null) {
                try {
                    // Chemin relatif au rapport (reports/rapport-execution.html)
                    Path rel = Paths.get("reports").toAbsolutePath().relativize(Paths.get(png));
                    t.addScreenCaptureFromPath(rel.toString().replace('\\', '/'));
                } catch (Exception e) {
                    t.log(Status.INFO, "Capture : " + png);
                }
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() == null ? "Test ignoré" : String.valueOf(result.getThrowable());
        CURRENT.get().log(Status.SKIP, escape(reason));
        System.out.println("    SKIPPED : " + result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        extent().flush();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
