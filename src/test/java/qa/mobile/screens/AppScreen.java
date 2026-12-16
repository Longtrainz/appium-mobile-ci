package qa.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * A screen of the My Demo App. Every screen has the same navigation, built differently on each platform:
 * Android has a header with a menu and a cart button, iOS has a bottom bar with Catalog / Cart / More.
 * The difference stays here; a test just calls openCart() or openMenu().
 */
public abstract class AppScreen extends BaseScreen {

    private static final String ANDROID_ID_PREFIX = "com.saucelabs.mydemoapp.android:id/";

    private final By cartButton = locator(accessibilityId("View cart"), accessibilityId("Cart-tab-item"));
    private final By menuButton = locator(accessibilityId("View menu"), accessibilityId("More-tab-item"));

    /**
     * Android: a TextView with an id. iOS: the badge has no identifier, so we look for a text that is a number.
     * Such a locator is fragile — the right fix is to ask the iOS developers for an accessibilityIdentifier.
     */
    private final By cartBadge = locator(androidId("cartTV"),
            AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText' AND name MATCHES '[0-9]+'"));

    protected AppScreen(AppiumDriver driver) {
        super(driver);
    }

    /** "productTV" → "com.saucelabs.mydemoapp.android:id/productTV". */
    protected static By androidId(String name) {
        return id(ANDROID_ID_PREFIX + name);
    }

    /** Android: the TextView with this id and this text, e.g. a product title in a list. */
    protected static By androidIdWithText(String name, String text) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + ANDROID_ID_PREFIX + name + "\").text(\"" + text + "\")");
    }

    /** iOS: a text field by its placeholder (the fields of this app have no identifiers). */
    protected static By iosFieldWithPlaceholder(String placeholder) {
        return AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeTextField' AND placeholderValue == '" + placeholder + "'");
    }

    @Step("Open the cart")
    public CartScreen openCart() {
        tap(cartButton);
        return new CartScreen(driver).waitUntilLoaded();
    }

    @Step("Open the menu")
    public MenuScreen openMenu() {
        tap(menuButton);
        return new MenuScreen(driver).waitUntilLoaded();
    }

    /** The number on the cart icon; 0 when the badge is hidden (empty cart). */
    public int cartCount() {
        var badge = textNow(cartBadge);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge);
    }
}
