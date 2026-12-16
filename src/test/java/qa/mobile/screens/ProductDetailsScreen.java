package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import qa.mobile.config.Platform;
import qa.mobile.data.Product;

import java.math.BigDecimal;

public final class ProductDetailsScreen extends AppScreen {

    /** Android: the big product image at the top (the catalog images are "Product Image", so no mix-up). */
    private final By screen = locator(
            accessibilityId("Displays selected product"), accessibilityId("ProductDetails-screen"));
    private final By price = locator(androidId("priceTV"), accessibilityId("Price"));
    private final By quantity = locator(androidId("noTV"), accessibilityId("Amount"));
    private final By plus = locator(accessibilityId("Increase item quantity"), accessibilityId("AddPlus Icons"));
    private final By minus = locator(accessibilityId("Decrease item quantity"), accessibilityId("SubtractMinus Icons"));
    private final By addToCart = locator(accessibilityId("Tap to add product to cart"), accessibilityId("AddToCart"));

    public ProductDetailsScreen(AppiumDriver driver) {
        super(driver);
    }

    ProductDetailsScreen waitUntilLoaded() {
        waitVisible(screen);
        return this;
    }

    /** The product name has no id on iOS, so the screen answers "is it this product?" instead of returning it. */
    public boolean isShowing(Product product) {
        return isDisplayed(locator(androidIdWithText("productTV", product.name().android()),
                iosText(product.name().ios())));
    }

    /** "$ 29.99" → 29.99 */
    public BigDecimal price() {
        return new BigDecimal(text(price).replace("$", "").trim());
    }

    public int quantity() {
        scrollTo(quantity);
        return Integer.parseInt(text(quantity));
    }

    @Step("Increase the quantity")
    public ProductDetailsScreen increaseQuantity() {
        scrollAndTap(plus);
        return this;
    }

    @Step("Decrease the quantity")
    public ProductDetailsScreen decreaseQuantity() {
        scrollAndTap(minus);
        return this;
    }

    /**
     * Android: waits until the cart badge changes — right after the tap it may still show the old number.
     * iOS updates the badge in the same tap handler, and its badge locator is a guess (no identifier),
     * so we do not make every iOS cart test depend on it.
     */
    @Step("Add to cart")
    public ProductDetailsScreen addToCart() {
        int before = cartCount();
        scrollAndTap(addToCart);
        if (platform == Platform.ANDROID) {
            waitUntil(() -> cartCount() > before, "the cart badge grows from " + before);
        }
        return this;
    }

    public boolean canAddToCart() {
        return scrollTo(addToCart).isEnabled();
    }
}
