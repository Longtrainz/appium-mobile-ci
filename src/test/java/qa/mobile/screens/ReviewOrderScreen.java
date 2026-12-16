package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** Checkout, step 3: the order summary. */
public final class ReviewOrderScreen extends AppScreen {

    private final By screen = locator(androidText("Review your order"), iosText("Review your order"));
    private final By placeOrder = locator(accessibilityId("Completes the process of checkout"),
            accessibilityId("Place Order"));

    public ReviewOrderScreen(AppiumDriver driver) {
        super(driver);
    }

    ReviewOrderScreen waitUntilLoaded() {
        waitVisible(screen);
        return this;
    }

    @Step("Place the order")
    public CheckoutCompleteScreen placeOrder() {
        scrollAndTap(placeOrder);
        return new CheckoutCompleteScreen(driver).waitUntilLoaded();
    }
}
