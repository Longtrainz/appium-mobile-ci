package qa.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.mobile.config.Config;
import qa.mobile.config.Platform;

/**
 * The login form. Here the platforms differ not only in locators but in behaviour:
 * Android shows errors as red text under the fields, iOS shows an alert "Validation Error!".
 * {@link #errorMessage()} hides that difference.
 */
public final class LoginScreen extends AppScreen {

    private final By username = locator(androidId("nameET"), AppiumBy.className("XCUIElementTypeTextField"));
    private final By password = locator(androidId("passwordET"),
            AppiumBy.className("XCUIElementTypeSecureTextField"));
    private final By loginButton = locator(accessibilityId("Tap to login with given credentials"),
            AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeButton' AND name == 'Login'"));

    private final By iosUsernameLabel = AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeStaticText' AND name == 'User Name'");

    private final By usernameError = androidId("nameErrorTV");
    private final By passwordError = androidId("passwordErrorTV");
    /** Class chain: a fast iOS-only query language, like XPath but evaluated by XCUITest itself. */
    private final By alertTexts = AppiumBy.iOSClassChain("**/XCUIElementTypeAlert/**/XCUIElementTypeStaticText");
    private final By alertOk = accessibilityId("OK");

    public LoginScreen(AppiumDriver driver) {
        super(driver);
    }

    LoginScreen waitUntilLoaded() {
        waitVisible(loginButton);
        return this;
    }

    /** Login from the menu: the app opens the catalog. */
    @Step("Log in as {user}")
    public CatalogScreen logIn(String user, String pass) {
        submit(user, pass);
        return new CatalogScreen(driver).waitUntilLoaded();
    }

    /** Login from the cart ("Proceed To Checkout"): the app continues to the shipping address. */
    @Step("Log in as {user} to check out")
    public ShippingAddressScreen logInToCheckout(String user, String pass) {
        submit(user, pass);
        return new ShippingAddressScreen(driver).waitUntilLoaded();
    }

    /** Fills the form and taps Login; stays on this screen when the app rejects the input. */
    @Step("Submit the login form: '{user}'")
    public LoginScreen submit(String user, String pass) {
        type(username, user);
        type(password, pass);
        // Move the touch away from the secure field before dismissing the iOS keyboard.
        // Otherwise XCTest can still report the Login button as covered after Escape.
        if (platform == Platform.IOS) {
            tap(iosUsernameLabel);
        }
        hideKeyboard();
        if (platform == Platform.IOS) {
            // XCTest can keep reporting visible=false after Escape. Check the actual hit target.
            new WebDriverWait(driver, Config.timeout())
                    .withMessage("Login button is enabled and hittable after keyboard dismissal")
                    .until(d -> {
                        var button = d.findElement(loginButton);
                        return button.isEnabled() && Boolean.parseBoolean(button.getAttribute("hittable"))
                                ? button : null;
                    }).click();
        } else {
            tap(loginButton);
        }
        return this;
    }

    /** The validation error. On iOS the alert is closed after reading it. */
    public String errorMessage() {
        if (platform == Platform.ANDROID) {
            waitAnyVisible(usernameError, passwordError);
            return isDisplayed(usernameError) ? text(usernameError) : text(passwordError);
        }
        var texts = texts(alertTexts); // [title "Validation Error!", message]
        tap(alertOk);
        return texts.getLast();
    }
}
