package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;

/**
 * Touch gestures with W3C Actions: one implementation for Android and iOS.
 * TouchAction / MultiTouchAction of the old Appium client are removed; the alternatives are W3C Actions (here)
 * and the platform "mobile:" commands ({@code mobile: scrollGesture} on Android, {@code mobile: scroll} on iOS).
 */
public final class Gestures {

    private static final Duration SWIPE_DURATION = Duration.ofMillis(600);
    private static final int MAX_SWIPES = 15;

    private Gestures() {
    }

    /** A finger goes down at {@code from}, moves to {@code to} and goes up. Coordinates are screen points. */
    public static void swipe(AppiumDriver driver, Point from, Point to) {
        var finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        var swipe = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), from.x, from.y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(SWIPE_DURATION, PointerInput.Origin.viewport(), to.x, to.y))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }

    /**
     * Scrolls the content down (the finger moves up), like a user reading a list. The swipe stays in the upper
     * part of the screen: an open on-screen keyboard covers the lower ~40%, and a swipe on it scrolls nothing.
     */
    public static void scrollDown(AppiumDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int x = size.width / 2;
        swipe(driver, new Point(x, (int) (size.height * 0.55)), new Point(x, (int) (size.height * 0.2)));
    }

    public static void scrollUp(AppiumDriver driver) {
        Dimension size = driver.manage().window().getSize();
        int x = size.width / 2;
        swipe(driver, new Point(x, (int) (size.height * 0.2)), new Point(x, (int) (size.height * 0.55)));
    }

    /**
     * Scrolls down until the element is on the screen. Lists render only the visible rows, so an element that
     * is further down does not exist yet: findElements returns nothing until we scroll to it.
     */
    public static WebElement scrollTo(AppiumDriver driver, By locator) {
        for (int swipes = 0; ; swipes++) {
            var found = driver.findElements(locator).stream().filter(WebElement::isDisplayed).findFirst();
            if (found.isPresent()) {
                return found.get();
            }
            if (swipes == MAX_SWIPES) {
                throw new NoSuchElementException("Not found after " + MAX_SWIPES + " swipes: " + locator);
            }
            // The end of the list: a swipe that changes nothing on the screen
            var before = driver.getPageSource();
            scrollDown(driver);
            if (driver.getPageSource().equals(before)) {
                throw new NoSuchElementException("Not found, scrolled to the end of the list: " + locator);
            }
        }
    }
}
