package qa.mobile.driver;

import io.appium.java_client.AppiumDriver;

import java.util.function.Supplier;

/**
 * Holds the driver of the current test. ThreadLocal: if tests ever run in parallel (several devices),
 * each thread gets its own session. Locally we run one test at a time on one emulator/simulator.
 */
public final class Drivers {

    private static final ThreadLocal<AppiumDriver> CURRENT = new ThreadLocal<>();

    private Drivers() {
    }

    public static AppiumDriver start(Supplier<AppiumDriver> factory) {
        var driver = factory.get();
        CURRENT.set(driver);
        return driver;
    }

    public static AppiumDriver current() {
        var driver = CURRENT.get();
        if (driver == null) {
            throw new IllegalStateException("No Appium session: the test did not start one");
        }
        return driver;
    }

    public static boolean isStarted() {
        return CURRENT.get() != null;
    }

    public static void quit() {
        var driver = CURRENT.get();
        CURRENT.remove();
        if (driver != null) {
            driver.quit();
        }
    }
}
