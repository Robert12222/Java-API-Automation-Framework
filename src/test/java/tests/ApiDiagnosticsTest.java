package tests;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import utils.ApiDiagnostics;

public class ApiDiagnosticsTest {

    @AfterMethod(alwaysRun = true)
    public void clearDiagnostics() {
        ApiDiagnostics.clear();
    }

    @Test(groups = {"regression", "security"})
    public void testPasswordRedaction() {

        String body = """
                {
                    "password": "test-password-123",
                    "totalprice": 250
                }
                """;

        String result =
                ApiDiagnostics.sanitiseBody(body, false);

        Assert.assertFalse(
                result.contains("test-password-123"));

        Assert.assertTrue(
                result.contains("[REDACTED]"));

        Assert.assertTrue(result.contains("250"));
    }

    @Test(groups = {"regression", "security"})
    public void testTokenRedaction() {

        String body = """
                {
                    "token": "test-token-456",
                    "access_token": "test-access-789",
                    "refreshToken": "test-refresh-123"
                }
                """;

        String result =
                ApiDiagnostics.sanitiseBody(body, false);

        Assert.assertFalse(
                result.contains("test-token-456"));

        Assert.assertFalse(
                result.contains("test-access-789"));

        Assert.assertFalse(
                result.contains("test-refresh-123"));
    }

    @Test(groups = {"regression", "security"})
    public void testNestedJsonRedaction() {

        String body = """
                {
                    "users": [
                        {
                            "username": "private-user",
                            "Password": "private-password",
                            "email": "test@example.com"
                        }
                    ],
                    "status": "active"
                }
                """;

        String result =
                ApiDiagnostics.sanitiseBody(body, false);

        Assert.assertFalse(
                result.contains("private-user"));

        Assert.assertFalse(
                result.contains("private-password"));

        Assert.assertFalse(
                result.contains("test@example.com"));

        Assert.assertTrue(result.contains("active"));
    }

    @Test(groups = {"regression", "security"})
    public void testAuthenticationBodyOmission() {

        String body = """
                {
                    "username": "demo-user",
                    "password": "demo-password"
                }
                """;

        String result =
                ApiDiagnostics.sanitiseBody(body, true);

        Assert.assertEquals(
                result,
                "[Authentication body omitted]");
    }

    @Test(groups = {"regression", "security"})
    public void testNonJsonBodyOmission() {

        String result =
                ApiDiagnostics.sanitiseBody(
                        "Sensitive plain text", false);

        Assert.assertEquals(
                result,
                "[Non-JSON body omitted]");
    }

    @Test(groups = {"regression", "security"})
    public void testOversizedBodyOmission() {

        String body = "x".repeat(10001);

        String result =
                ApiDiagnostics.sanitiseBody(body, false);

        Assert.assertEquals(
                result,
                "[Body omitted: size limit exceeded]");
    }

    @Test(groups = {"regression", "security"})
    public void testEmptyBodyHandling() {

        Assert.assertEquals(
                ApiDiagnostics.sanitiseBody("", false),
                "[No body]");

        Assert.assertEquals(
                ApiDiagnostics.sanitiseBody(null, false),
                "[No body]");
    }

    @Test(groups = {"regression", "security"})
    public void testDiagnosticHistoryCleanup() {

        ApiDiagnostics.record("Test HTTP exchange");

        Assert.assertTrue(
                ApiDiagnostics.getHistory()
                        .contains("Test HTTP exchange"));

        ApiDiagnostics.clear();

        Assert.assertTrue(
                ApiDiagnostics.getHistory().isEmpty());
    }
}