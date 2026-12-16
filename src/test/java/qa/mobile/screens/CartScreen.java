package qa.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import qa.mobile.config.Platform;
import qa.mobile.data.Product;

import java.math.BigDecimal;

/**
 * The cart. Totals have no identifiers on iOS, so they are found by the shape of the text:
 * "1 Items" and "$29.99". The Android app shows the total as "$ 29.99" (with a space).
 */
public final class CartScreen extends AppScreen {

    private final By filledCart = locator(accessibilityId("Confirms products for checkout"),
            accessibilityId("ProceedToCheckout"));
    private final By emptyCart = locator(androidId("noItemTitleTV"), accessibilityId("Cart-screen"));
    /**
     * iOS: no identifier. "ENDSWITH ' Items'" was not enough: the hidden empty-cart title "No Items" also ends
     * with " Items" and came first. A number in front tells the total apart: "1 Items", "3 Items".
     */
    private final By totalItems = locator(androidId("itemsTV"),
            AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText' AND name MATCHES '[0-9]+ Items'"));
    private final By totalPrice = locator(androidId("totalPriceTV"),
            AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeStaticText' AND label MATCHES '[$][0-9]+[.][0-9]{2}'"));
    private final By plus = locator(accessibilityId("Increase item quantity"), accessibilityId("AddPlus Icons"));
    private final By remove = locator(accessibilityId("Removes product from cart"), accessibilityId("Remove Item"));
    private final By noItems = locator(androidId("noItemTitleTV"), accessibilityId("No Items"));

    public CartScreen(AppiumDriver driver) {
        super(driver);
    }

    CartScreen waitUntilLoaded() {
        waitAnyVisible(filledCart, emptyCart);
        return this;
    }

    public boolean contains(Product product) {
        return isDisplayed(locator(androidIdWithText("titleTV", product.name().android()),
                iosText(product.name().ios())));
    }

    /** "2 Items" → 2. The sum of quantities, not the number of rows. */
    public int totalItems() {
        scrollTo(totalItems);
        return parseItems(text(totalItems));
    }

    private static int parseItems(String text) {
        return Integer.parseInt(text.replace("Items", "").trim());
    }

    /** "$ 59.98" or "$59.98" → 59.98 */
    public BigDecimal totalPrice() {
        scrollTo(totalPrice);
        return new BigDecimal(text(totalPrice).replace("$", "").trim());
    }

    @Step("Increase the quantity of the first item")
    public CartScreen increaseFirstItemQuantity() {
        int before = totalItems();
        tap(plus);
        waitUntil(() -> parseItems(textNow(totalItems)) == before + 1, "total items becomes " + (before + 1));
        return this;
    }

    /**
     * Waits until there is one row less. Android blocks the screen for 5 s after "Remove Item" (on purpose,
     * to test waits), so this takes a while there.
     */
    @Step("Remove the first item")
    public CartScreen removeFirstItem() {
        int rows = countNow(remove);
        tap(remove);
        waitUntil(() -> countNow(remove) == rows - 1, "the cart has " + (rows - 1) + " rows");
        return this;
    }

    /**
     * iOS keeps the "No Items" view in the element tree even when the cart has items (it is only covered),
     * so on iOS "empty" means "no Remove buttons".
     */
    public boolean isEmpty() {
        return platform == Platform.ANDROID ? isDisplayed(noItems) : !isDisplayed(remove);
    }

    /** Not logged in: the app asks to log in first. */
    @Step("Proceed to checkout")
    public LoginScreen proceedToCheckout() {
        scrollAndTap(filledCart);
        return new LoginScreen(driver).waitUntilLoaded();
    }
}
