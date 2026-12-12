
package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import config.ApiConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ExtentReportManager {

    private static ExtentReports extentReports;
    private static String reportPath;

    private ExtentReportManager() {
        // Prevent instantiation
    }

    public static synchronized ExtentReports getInstance() {

        if (extentReports == null) {

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern(
                            "yyyy-MM-dd_HH-mm-ss-SSS"));

            Path reportDirectory = Path.of(
                    "target", "reports");

            try {
                Files.createDirectories(reportDirectory);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "Unable to create report directory", e);
            }

            reportPath = reportDirectory.resolve(
                    "API-Test-Report-" + timestamp + ".html")
                    .toString();

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(reportPath);

            sparkReporter.config().setTheme(Theme.DARK);

            sparkReporter.config().setDocumentTitle(
                    "Java API Automation Report");

            sparkReporter.config().setReportName(
                    "REST Assured API Test Execution");

            extentReports = new ExtentReports();

            extentReports.attachReporter(sparkReporter);

            extentReports.setSystemInfo(
                    "Framework", "Java REST Assured");

            extentReports.setSystemInfo(
                    "Test Runner", "TestNG");

            extentReports.setSystemInfo(
                    "Application", "Restful Booker");

            extentReports.setSystemInfo(
                    "Base URL", ApiConfig.getBaseUrl());

            extentReports.setSystemInfo(
                    "Java Version",
                    System.getProperty("java.version"));

            extentReports.setSystemInfo(
                    "Operating System",
                    System.getProperty("os.name"));

            extentReports.setSystemInfo(
                    "Parallel Mode",
                    System.getProperty("parallel", "methods"));

            extentReports.setSystemInfo(
                    "Thread Count",
                    System.getProperty("threadCount", "4"));
        }

        return extentReports;
    }

    public static synchronized void flush() {

        if (extentReports != null) {
            extentReports.flush();
        }
    }

    public static synchronized String getReportPath() {
        return reportPath;
    }
}
