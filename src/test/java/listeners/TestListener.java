package listeners;

import base.DriverFactory;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.ExtentManager;
import utils.ScreenshotUtil;

public class TestListener implements ITestListener {
    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        LOG.info("=== STARTING TEST: {} ===", name);
        ExtentTest test = ExtentManager.getExtent().createTest(name, result.getMethod().getDescription());
        test.assignCategory(result.getMethod().getGroups());
        ExtentManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("=== PASSED: {} ===", result.getMethod().getMethodName());
        ExtentManager.getTest().log(Status.PASS, "Scenario passed successfully.");
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String name = result.getMethod().getMethodName();
        LOG.error("=== FAILED: {} ===", name, result.getThrowable());
        ExtentTest test = ExtentManager.getTest();
        test.fail(result.getThrowable());

        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            ScreenshotUtil.savePng(driver, name);
            String base64 = ScreenshotUtil.captureBase64(driver);
            test.fail("Failure Screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("=== SKIPPED: {} ===", result.getMethod().getMethodName());
        ExtentManager.getTest().log(Status.SKIP, result.getThrowable());
        ExtentManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getExtent().flush();
    }
}