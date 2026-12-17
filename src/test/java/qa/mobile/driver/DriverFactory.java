package qa.mobile.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.SessionNotCreatedException;
import qa.mobile.config.Config;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Creates Appium sessions. Two kinds of session, each for both platforms:
 * <ul>
 *   <li>native app: the Sauce Labs My Demo App, installed from {@code apps/};</li>
 *   <li>mobile browser: Chrome on Android, Safari on iOS — the same WebDriver API as Selenium on desktop.</li>
 * </ul>
 * Capabilities are set with typed options classes (UiAutomator2Options, XCUITestOptions): they replaced
 * DesiredCapabilities + MobileCapabilityType of Appium 1.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static AppiumDriver nativeApp() {
        return switch (Config.platform()) {
            case ANDROID -> new AndroidDriver(appiumUrl(), androidOptions()
                    .setApp(Config.androidApp().toString())
                    // The launcher activity is a splash screen that closes itself: wait for any activity of the app
                    .setAppWaitActivity("com.saucelabs.mydemoapp.android.view.activities.*")
                    // The app asks for location and camera permissions on some screens
                    .setAutoGrantPermissions(true));
            case IOS -> startIosApp(iosOptions()
                    .setApp(Config.iosApp().toString())
                    // Product names are translated: force English, whatever the simulator language is
                    .setLanguage("en")
                    .setLocale("en_US"));
        };
    }

    private static IOSDriver startIosApp(XCUITestOptions options) {
        try {
            return new IOSDriver(appiumUrl(), options);
        } catch (SessionNotCreatedException first) {
            // Retry only a simulator launch timeout before the test body starts.
            String message = first.getMessage();
            if (!Boolean.parseBoolean(System.getenv("GITHUB_ACTIONS"))
                    || !message.contains("XCTDaemonErrorDomain Code=5")
                    || !message.contains("Timed out attempting to launch app")) {
                throw first;
            }
            System.err.println("::warning::XCTest timed out launching the app. Retrying session creation once.");
            try {
                return new IOSDriver(appiumUrl(), options);
            } catch (RuntimeException second) {
                second.addSuppressed(first);
                throw second;
            }
        }
    }

    public static AppiumDriver mobileBrowser() {
        return switch (Config.platform()) {
            case ANDROID -> {
                var options = androidOptions().withBrowserName("Chrome");
                // Skip the "Welcome to Chrome" screens of a fresh emulator
                options.setChromeOptions(
                        Map.of("args", List.of("--disable-fre", "--no-first-run", "--no-default-browser-check")));
                yield new AndroidDriver(appiumUrl(), options);
            }
            case IOS -> new IOSDriver(appiumUrl(), iosOptions().withBrowserName("Safari")
                    .setWebviewConnectTimeout(Duration.ofSeconds(30)));
        };
    }

    /** Settings shared by the app and the browser sessions on Android. */
    private static UiAutomator2Options androidOptions() {
        var options = new UiAutomator2Options()
                // Without a command for this long Appium ends the session (e.g. the test hangs on a breakpoint)
                .setNewCommandTimeout(Duration.ofMinutes(5));
        if (!Config.androidAvd().isEmpty()) {
            // Appium starts this emulator itself if it is not running yet
            options.setAvd(Config.androidAvd()).setAvdLaunchTimeout(Duration.ofMinutes(3));
        }
        if (!Config.androidPlatformVersion().isEmpty()) {
            options.setPlatformVersion(Config.androidPlatformVersion());
        }
        return options;
    }

    private static XCUITestOptions iosOptions() {
        var options = new XCUITestOptions()
                .setDeviceName(Config.iosDeviceName())
                .setPlatformVersion(Config.iosPlatformVersion())
                .setNewCommandTimeout(Duration.ofMinutes(5))
                // The first session builds WebDriverAgent (the iOS-side server of Appium): that takes minutes
                .setWdaLaunchTimeout(Duration.ofMinutes(5))
                // The iOS app cannot close the on-screen keyboard (no Done key, Return does nothing), and the keyboard
                // covers the buttons under the forms. With the Mac keyboard "connected" a key press from it collapses
                // the on-screen keyboard (BaseScreen.hideKeyboard). Appium applies it when it starts the Simulator app,
                // so quit a running Simulator once after changing this
                .setConnectHardwareKeyboard(true);
        String udid = System.getenv("IOS_DEVICE_UDID");
        if (udid != null && !udid.isBlank()) {
            options.setUdid(udid).setSimulatorStartupTimeout(Duration.ofMinutes(5));
        }
        return options;
    }

    private static URL appiumUrl() {
        try {
            return URI.create(Config.appiumUrl()).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid appium.url: " + Config.appiumUrl(), e);
        }
    }
}
