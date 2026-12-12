
package listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IConfigurationListener;
import org.testng.IExecutionListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.ApiDiagnostics;
import utils.ExtentReportManager;

import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class TestListener implements
        ITestListener,
        IExecutionListener,
        IConfigurationListener,
        IInvokedMethodListener {

    private static final Logger logger =
            LoggerFactory.getLogger(TestListener.class);

    private final ConcurrentHashMap<ITestResult, ExtentTest>
            activeTests = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, AtomicInteger>
            invocationCounters = new ConcurrentHashMap<>();

    @Override
    public void onExecutionStart() {

        ExtentReportManager.getInstance();

        logger.info("API test execution started");
    }

    @Override
    public void beforeInvocation(
            IInvokedMethod method,
            ITestResult result) {

        ApiDiagnostics.clear();
    }

    @Override
    public void afterInvocation(
            IInvokedMethod method,
            ITestResult result) {

        try {

            if (result.getThrowable() != null
                    && result.getStatus()
                    != ITestResult.SKIP) {

                String testName =
                        result.getTestClass()
                                .getRealClass()
                                .getSimpleName()
                                + "."
                                + result.getMethod()
                                .getMethodName();

                try {

                    Path evidence =
                            ApiDiagnostics.saveFailure(
                                    testName,
                                    result.getThrowable());

                    result.setAttribute(
                            "apiDiagnosticFile",
                            evidence.toString());

                    result.setAttribute(
                            "apiDiagnosticHistory",
                            ApiDiagnostics.getHistory());

                    logger.info(
                            "Failure diagnostics saved: {}",
                            evidence);

                } catch (Exception e) {

                    logger.warn(
                            "Unable to save diagnostics: {}",
                            e.getClass().getSimpleName());
                }
            }

        } finally {

            ApiDiagnostics.clear();
        }
    }

    @Override
    public void onTestStart(ITestResult result) {

        getOrCreateTest(result);

        logger.info(
                "Starting test: {}",
                result.getMethod().getMethodName());
    }

    private ExtentTest getOrCreateTest(ITestResult result) {

        return activeTests.computeIfAbsent(result, key -> {

            String className =
                    key.getTestClass().getRealClass()
                            .getSimpleName();

            String methodName =
                    key.getMethod().getMethodName();

            String testKey = className + "." + methodName;

            int invocation = invocationCounters
                    .computeIfAbsent(
                            testKey,
                            name -> new AtomicInteger())
                    .incrementAndGet();

            String testName = testKey;

            if (key.getParameters().length > 0) {

                testName += " [Invocation "
                        + invocation + "]";
            }

            ExtentTest test = ExtentReportManager
                    .getInstance()
                    .createTest(testName);

            test.assignCategory(className);

            for (String group :
                    key.getMethod().getGroups()) {

                test.assignCategory(group);
            }

            test.assignDevice(
                    Thread.currentThread().getName());

            test.info("Test execution started");

            return test;
        });
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        ExtentTest test = getOrCreateTest(result);

        test.pass("Test completed successfully");

        logDuration(test, result);

        activeTests.remove(result);

        logger.info(
                "PASSED: {}",
                result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = getOrCreateTest(result);

        test.fail("Test execution failed");

        logFailure(test, result);

        attachDiagnostics(test, result);

        logDuration(test, result);

        activeTests.remove(result);

        logger.error(
                "FAILED: {}",
                result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        ExtentTest test = getOrCreateTest(result);

        test.skip("Test execution skipped");

        logFailure(test, result);

        attachDiagnostics(test, result);

        logDuration(test, result);

        activeTests.remove(result);

        logger.warn(
                "SKIPPED: {}",
                result.getMethod().getMethodName());
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {

        String name = result.getTestClass()
                .getRealClass().getSimpleName()
                + "."
                + result.getMethod().getMethodName();

        ExtentTest test = ExtentReportManager
                .getInstance()
                .createTest("Configuration failure: " + name);

        test.assignCategory("Configuration");

        test.fail("Test setup or teardown failed");

        logFailure(test, result);

        attachDiagnostics(test, result);

        logDuration(test, result);

        logger.error("Configuration failure: {}", name);
    }

    private void attachDiagnostics(
            ExtentTest test, ITestResult result) {

        Object file = result.getAttribute(
                "apiDiagnosticFile");

        Object history = result.getAttribute(
                "apiDiagnosticHistory");

        if (file != null) {

            test.info("Diagnostic file: " + file);
        }

        if (history instanceof String evidence
                && !evidence.isBlank()) {

            test.info("HTTP request and response evidence");

            test.info(
                    MarkupHelper.createCodeBlock(
                            evidence));
        }
    }

    private void logDuration(
            ExtentTest test, ITestResult result) {

        long duration = Math.max(
                0,
                result.getEndMillis()
                        - result.getStartMillis());

        test.info("Execution duration: "
                + duration + " ms");
    }

    private void logFailure(
            ExtentTest test, ITestResult result) {

        Throwable throwable = result.getThrowable();

        if (throwable == null) {
            return;
        }

        test.info("Exception type: "
                + throwable.getClass().getName());

        StringBuilder stackTrace = new StringBuilder();

        StackTraceElement[] frames =
                throwable.getStackTrace();

        int limit = Math.min(frames.length, 30);

        for (int i = 0; i < limit; i++) {

            stackTrace.append("at ")
                    .append(frames[i])
                    .append(System.lineSeparator());
        }

        test.info(
                MarkupHelper.createCodeBlock(
                        stackTrace.toString()));

        for (Throwable suppressed :
                throwable.getSuppressed()) {

            test.info("Suppressed exception: "
                    + suppressed.getClass().getName());
        }
    }

    @Override
    public void onExecutionFinish() {

        ExtentReportManager.flush();

        activeTests.clear();
        invocationCounters.clear();

        logger.info("API test execution completed");

        logger.info(
                "ExtentReports generated: {}",
                ExtentReportManager.getReportPath());
    }
}
