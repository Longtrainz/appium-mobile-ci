package qa.mobile.tests;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import qa.mobile.config.Config;
import qa.mobile.config.Platform;
import qa.mobile.driver.Drivers;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

/**
 * A new Appium session for every test: the app (or browser) starts clean, so tests do not depend on each other
 * and can run in any order. On failure the screenshot, the screen source and the device log go to Allure.
 */
public abstract class BaseTest {

    protected AppiumDriver driver;

    /** Native app or browser: decided by the subclass. */
    protected abstract AppiumDriver createDriver();

    @BeforeSuite(alwaysRun = true)
    public void describeRunInReport() throws IOException {
        // Shown on the Allure report overview: which platform and settings this run used
        var results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        Files.createDirectories(results);
        Files.writeString(results.resolve("environment.properties"), String.join("\n",
                "platform=" + Config.platform(),
                "appium.url=" + Config.appiumUrl(),
                "device=" + device()));
    }

    private static String device() {
        if (Config.platform() == Platform.IOS) {
            return Config.iosDeviceName() + " (iOS " + Config.iosPlatformVersion() + ")";
        }
        return Config.androidAvd().isEmpty() ? "the running Android device" : Config.androidAvd();
    }

    @BeforeMethod(alwaysRun = true)
    public void startSession() {
        driver = Drivers.start(this::createDriver);
    }

    @AfterMethod(alwaysRun = true)
    public void endSession(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE && Drivers.isStarted()) {
                attachFailureDetails();
            }
        } finally {
            Drivers.quit();
        }
    }

    private void attachFailureDetails() {
        attach("Screenshot", "image/png", "png", () -> driver.getScreenshotAs(OutputType.BYTES));
        // The element tree of the screen (XML) or the page HTML: shows which locators would have worked
        attach("Page source", "text/xml", "xml",
                () -> driver.getPageSource().getBytes(StandardCharsets.UTF_8));
        if (Config.platform() == Platform.ANDROID) {
            // App crashes and exceptions are in the device log, not in the test output
            attach("Logcat (last 300 lines)", "text/plain", "txt", () -> {
                var lines = driver.manage().logs().get("logcat").getAll();
                return lines.subList(Math.max(0, lines.size() - 300), lines.size()).stream()
                        .map(entry -> entry.getMessage())
                        .collect(Collectors.joining("\n"))
                        .getBytes(StandardCharsets.UTF_8);
            });
        }
    }

    /** A failing attachment must not hide the real failure of the test. */
    private static void attach(String name, String type, String extension, ContentSupplier content) {
        try {
            Allure.addAttachment(name, type, new ByteArrayInputStream(content.get()), extension);
        } catch (Exception e) {
            Allure.addAttachment(name + " (not available)", e.toString());
        }
    }

    @FunctionalInterface
    private interface ContentSupplier {
        byte[] get() throws Exception;
    }
}
