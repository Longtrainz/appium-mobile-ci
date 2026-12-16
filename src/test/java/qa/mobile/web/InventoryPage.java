package qa.mobile.web;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** The product list. On a phone the page switches to the mobile layout: one product per row, menu behind a burger. */
public final class InventoryPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");
    private static final By ITEM_PRICES = dataTest("inventory-item-price");
    private static final By SORT = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By CART_LINK = dataTest("shopping-cart-link");

    public InventoryPage(AppiumDriver driver) {
        super(driver);
    }

    InventoryPage waitUntilLoaded() {
        waitVisible(TITLE);
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    public List<String> productNames() {
        return texts(ITEM_NAMES);
    }

    public List<String> productPrices() {
        return texts(ITEM_PRICES);
    }

    /**
     * A native &lt;select&gt;: on a phone it opens the system picker, which is not part of the page.
     * Selenium's Select sets the option through the DOM and does not need the picker.
     */
    @Step("Sort products: {option}")
    public InventoryPage sortBy(String option) {
        new Select(waitVisible(SORT)).selectByVisibleText(option);
        return this;
    }

    /**
     * Every "Add to cart" button has the same data-test="add-to-cart", so we first find the product card by its
     * name and then the button inside it. One of the few places where XPath is the right tool: CSS cannot select
     * a parent by the text of a child.
     */
    @Step("Add '{productName}' to the cart")
    public InventoryPage addToCart(String productName) {
        tap(By.xpath("//*[@data-test='inventory-item']"
                + "[.//*[@data-test='inventory-item-name' and normalize-space()='" + productName + "']]"
                + "//button[@data-test='add-to-cart']"));
        return this;
    }

    /** 0 when the badge is not shown (empty cart). */
    public int cartCount() {
        return isDisplayed(CART_BADGE) ? Integer.parseInt(text(CART_BADGE)) : 0;
    }

    @Step("Open the cart")
    public CartPage openCart() {
        tap(CART_LINK);
        return new CartPage(driver).waitUntilLoaded();
    }
}
