package qa.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.mobile.config.Config;
import qa.mobile.config.Platform;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Base class of all screens. Two rules of the framework live here:
 * <ol>
 *   <li><b>One screen class for both platforms.</b> A locator is declared as a pair with {@link #locator(By, By)};
 *       the pair is resolved once, so the rest of the screen does not know which platform it runs on.</li>
 *   <li><b>Every action waits explicitly.</b> No implicit wait and no Thread.sleep: tap, type and text wait until
 *       the element is ready, for at most {@code timeout.seconds}.</li>
 * </ol>
 * Screens do not assert: they act and return state; tests check it.
 */
public abstract class BaseScreen {

    protected final AppiumDriver driver;
    protected final Platform platform = Config.platform();

    protected BaseScreen(AppiumDriver driver) {
        this.driver = driver;
    }

    /** A new wait for every call: the message belongs to this wait only, nested waits do not overwrite it. */
    private WebDriverWait wait(String message) {
        var wait = new WebDriverWait(driver, Config.timeout());
        wait.withMessage(message);
        return wait;
    }

    /** The locator for the current platform. */
    protected final By locator(By android, By ios) {
        return platform == Platform.ANDROID ? android : ios;
    }

    /**
     * Accessibility id: content-desc on Android, accessibilityIdentifier (the "name" attribute) on iOS.
     * The most stable locator on both platforms; ask developers to add one when it is missing.
     */
    protected static By accessibilityId(String id) {
        return AppiumBy.accessibilityId(id);
    }

    /** Android resource-id, e.g. "com.saucelabs.mydemoapp.android:id/productTV". */
    protected static By id(String resourceId) {
        return AppiumBy.id(resourceId);
    }

    /** iOS: an element whose label or name equals the text (fast native query, unlike XPath). */
    protected static By iosText(String text) {
        return AppiumBy.iOSNsPredicateString("label == '" + text + "' OR name == '" + text + "'");
    }

    /** Android: an element with exactly this visible text (UiAutomator selector, fast, unlike XPath). */
    protected static By androidText(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
    }

    protected WebElement waitVisible(By locator) {
        return wait(locator + " is visible")
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for any condition of the app, e.g. "the total becomes 2". The condition should read the screen without
     * waiting (see {@link #textNow(By)}); an exception inside it (element re-rendered, text not a number yet) means
     * "not yet", not "fail".
     */
    protected void waitUntil(BooleanSupplier condition, String description) {
        wait(description).until(ignored -> {
            try {
                return condition.getAsBoolean();
            } catch (RuntimeException e) {
                return false;
            }
        });
    }

    protected void waitGone(By locator) {
        wait(locator + " disappears")
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        wait(locator + " is clickable")
                .until(ExpectedConditions.elementToBeClickable(locator))
                .click();
    }

    protected void type(By locator, String value) {
        var field = waitVisible(locator);
        field.clear();
        field.sendKeys(value);
    }

    protected String text(By locator) {
        return textOf(waitVisible(locator));
    }

    /**
     * Android: the text attribute. iOS: the label — getText() returns the "value" attribute first, and for some
     * elements value is empty or a placeholder, while label is what the user sees.
     */
    protected String textOf(WebElement element) {
        var text = platform == Platform.IOS ? element.getAttribute("label") : element.getText();
        return text == null ? "" : text.trim();
    }

    /** Waits until one of the locators is visible: for screens with two states (e.g. a cart that may be empty). */
    protected void waitAnyVisible(By... locators) {
        ExpectedCondition<?>[] conditions = Arrays.stream(locators)
                .map(ExpectedConditions::visibilityOfElementLocated)
                .toArray(ExpectedCondition<?>[]::new);
        wait("one of " + Arrays.toString(locators) + " is visible")
                .until(ExpectedConditions.or(conditions));
    }

    /** For elements below the fold: scroll to the element, then tap it. */
    protected void scrollAndTap(By locator) {
        scrollTo(locator);
        tap(locator);
    }

    /** For fields below the fold: scroll to the field, then type. */
    protected void scrollAndType(By locator, String value) {
        scrollTo(locator);
        type(locator, value);
    }

    /** The text right now, without waiting; "" when the element is not on the screen. For waitUntil conditions. */
    protected String textNow(By locator) {
        return driver.findElements(locator).stream().findFirst().map(this::textOf).orElse("");
    }

    /** How many such elements are on the screen right now. */
    protected int countNow(By locator) {
        return driver.findElements(locator).size();
    }

    /** Checks right now, without waiting: for "is it there?" questions after the screen has loaded. */
    protected boolean isDisplayed(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected List<String> texts(By locator) {
        waitVisible(locator);
        return driver.findElements(locator).stream().map(this::textOf).toList();
    }

    protected WebElement scrollTo(By locator) {
        return Gestures.scrollTo(driver, locator);
    }

    /**
     * The keyboard can cover the button under a form: hide it before tapping. iOS has no system command for that:
     * the driver taps a "Done" key, and an app may have none (number pad, or the demo app: Return does nothing).
     * Then iOS gets one more try, {@link #pressHardwareKey()}.
     */
    protected void hideKeyboard() {
        try {
            if (Boolean.TRUE.equals(driver.executeScript("mobile: isKeyboardShown"))) {
                driver.executeScript("mobile: hideKeyboard");
            }
        } catch (WebDriverException e) {
            if (platform == Platform.IOS) {
                pressHardwareKey();
            }
        }
    }

    /**
     * iOS simulator only. The simulator has the Mac keyboard "connected" (connectHardwareKeyboard in DriverFactory),
     * but a tap on a field still opens the on-screen keyboard. A key press from the hardware keyboard collapses it,
     * like typing on a Bluetooth keyboard does on an iPhone. Escape changes nothing in a text field.
     */
    private void pressHardwareKey() {
        try {
            driver.executeScript("mobile: keys", Map.of("keys", List.of("XCUIKeyboardKeyEscape")));
        } catch (WebDriverException e) {
            // Not fatal: the test fails later with a clear message if the keyboard really covers the button
        }
    }
}
