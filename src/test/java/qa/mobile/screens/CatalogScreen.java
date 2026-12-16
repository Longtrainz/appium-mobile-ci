package qa.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import qa.mobile.data.Product;

import java.util.List;

/** The product list: the first screen of the app. */
public final class CatalogScreen extends AppScreen {

    private final By screen = locator(androidId("productTV"), accessibilityId("Catalog-screen"));
    private final By productNames = locator(androidId("titleTV"), accessibilityId("Product Name"));

    /** iOS: the sort icon has no identifier and is called just "Button" (its title in Interface Builder). */
    private final By sortButton = locator(androidId("sortIV"),
            AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeButton' AND name == 'Button'"));

    public CatalogScreen(AppiumDriver driver) {
        super(driver);
    }

    public CatalogScreen waitUntilLoaded() {
        waitVisible(screen);
        waitVisible(productNames);
        return this;
    }

    /** The names of the products that are on the screen now (the list renders only visible rows). */
    public List<String> visibleProductNames() {
        return texts(productNames);
    }

    @Step("Sort products: {sort}")
    public CatalogScreen sortBy(Sort sort) {
        tap(sortButton);
        tap(locator(accessibilityId(sort.android), accessibilityId(sort.ios)));
        return waitUntilLoaded();
    }

    /** Scrolls the list until the product is on the screen. */
    @Step("Scroll to '{product}'")
    public boolean scrollToProduct(Product product) {
        return scrollTo(nameOf(product)).isDisplayed();
    }

    @Step("Open '{product}'")
    public ProductDetailsScreen openProduct(Product product) {
        // Android: only the image of an item is clickable, so we tap the image next to the title
        scrollAndTap(locator(
                AppiumBy.xpath("//*[@text='" + product.name().android() + "']/.."
                        + "/*[@content-desc='Product Image']"),
                nameOf(product)));
        return new ProductDetailsScreen(driver).waitUntilLoaded();
    }

    private By nameOf(Product product) {
        return locator(
                androidIdWithText("titleTV", product.name().android()),
                // iOS: every name has the identifier "Product Name"; the label is the name itself
                AppiumBy.iOSNsPredicateString(
                        "name == 'Product Name' AND label == '" + product.name().ios() + "'"));
    }

    /** Options of the sort dialog: content-desc on Android, button names on iOS. */
    public enum Sort {
        NAME_ASCENDING("Ascending order by name", "Name - Ascending"),
        NAME_DESCENDING("Descending order by name", "Name - Descending"),
        PRICE_ASCENDING("Ascending order by price", "Price - Ascending"),
        PRICE_DESCENDING("Descending order by price", "Price - Descending");

        private final String android;
        private final String ios;

        Sort(String android, String ios) {
            this.android = android;
            this.ios = ios;
        }
    }
}
