package qa.mobile.tests.web;

import io.appium.java_client.AppiumDriver;
import qa.mobile.driver.DriverFactory;
import qa.mobile.tests.BaseTest;

/** Tests of a website in the phone browser: Chrome on the Android emulator, Safari on the iOS simulator. */
public abstract class BaseWebTest extends BaseTest {

    @Override
    protected AppiumDriver createDriver() {
        return DriverFactory.mobileBrowser();
    }
}
