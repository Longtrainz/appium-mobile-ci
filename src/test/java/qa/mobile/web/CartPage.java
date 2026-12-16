package qa.mobile.web;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

import java.util.List;

public final class CartPage extends BasePage {

    private static final By CART_LIST = dataTest("cart-list");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");

    public CartPage(AppiumDriver driver) {
        super(driver);
    }

    CartPage waitUntilLoaded() {
        waitVisible(CART_LIST);
        return this;
    }

    public List<String> productNames() {
        return isDisplayed(ITEM_NAMES) ? texts(ITEM_NAMES) : List.of();
    }
}
