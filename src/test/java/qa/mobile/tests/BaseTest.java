package qa.mobile.tests;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidStartScreenRecordingOptions;
import io.appium.java_client.ios.IOSStartScreenRecordingOptions;
import io.appium.java_client.screenrecording.CanRecordScreen;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.logging.LogEntry;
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
import java.time.Duration;
import java.util.Base64;
import java.util.stream.Collectors;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

/**
 * A new Appium session for every test: the app (or browser) starts clean, so tests do not depend on each other
 * and can run in any order. On failure diagnostics and optional screen recordings go to Allure.
 */
public abstract class BaseTest {

    protected AppiumDriver driver;
    private boolean recording;

    /** Native app or browser: decided by the subclass. */
    protected abstract AppiumDriver createDriver();

    @Step("Demo failure — intentionally expect 999 items after adding one")
    protected void demonstrateCartFailure(int actualCount) {
        assertThat(actualCount).as("Demo failure").isEqualTo(999);
    }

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
        if (!Boolean.parseBoolean(System.getenv("RECORD_VIDEO"))) {
            return;
        }
        try {
            var recorder = (CanRecordScreen) driver;
            var limit = Duration.ofSeconds(180);
            if (Config.platform() == Platform.ANDROID) {
                recorder.startRecordingScreen(AndroidStartScreenRecordingOptions.startScreenRecordingOptions()
                        .withTimeLimit(limit).withBitRate(1_000_000));
            } else {
                recorder.startRecordingScreen(IOSStartScreenRecordingOptions.startScreenRecordingOptions()
                        .withTimeLimit(limit).withVideoType("libx264").withFps(10).withVideoScale("480:-2"));
            }
            recording = true;
        } catch (RuntimeException e) {
            System.err.println("Could not start screen recording: " + e.getMessage());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void endSession(ITestResult result) {
        try {
            boolean failed = result.getStatus() == ITestResult.FAILURE && Drivers.isStarted();
            try {
                if (failed) {
                    attachFailureDetails();
                }
            } finally {
                if (recording) {
                    recording = false;
                    stopRecording(failed);
                }
            }
        } finally {
            Drivers.quit();
        }
    }

    private void stopRecording(boolean failed) {
        try {
            String video = ((CanRecordScreen) driver).stopRecordingScreen();
            if (failed && video != null && !video.isBlank()) {
                attach("Screen recording", "video/mp4", "mp4", () -> Base64.getDecoder().decode(video));
            }
        } catch (RuntimeException e) {
            System.err.println("Could not save screen recording: " + e.getMessage());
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
                        .map(LogEntry::getMessage)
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
