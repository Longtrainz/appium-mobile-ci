package qa.mobile.tests.app;

import io.appium.java_client.AppiumDriver;
import org.testng.SkipException;
import qa.mobile.config.Config;
import qa.mobile.config.Platform;
import qa.mobile.driver.DriverFactory;
import qa.mobile.screens.CatalogScreen;
import qa.mobile.tests.BaseTest;

/** Tests of the native My Demo App. The same test classes run on Android and on iOS. */
public abstract class BaseAppTest extends BaseTest {

    @Override
    protected AppiumDriver createDriver() {
        return DriverFactory.nativeApp();
    }

    /** The app starts on the catalog. */
    protected CatalogScreen catalog() {
        return new CatalogScreen(driver).waitUntilLoaded();
    }

    /**
     * For features that exist on one platform only. The test is reported as skipped with the reason,
     * not silently passed: the report shows what was not checked.
     */
    protected static void onlyOn(Platform platform, String reason) {
        if (Config.platform() != platform) {
            throw new SkipException("Only on " + platform + ": " + reason);
        }
    }
}
