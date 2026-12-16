package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public final class CheckoutCompleteScreen extends AppScreen {

    private final By title = locator(androidId("completeTV"), iosText("Checkout Complete"));
    private final By continueShopping = locator(accessibilityId("Tap to open catalog"),
            accessibilityId("ContinueShopping"));

    public CheckoutCompleteScreen(AppiumDriver driver) {
        super(driver);
    }

    CheckoutCompleteScreen waitUntilLoaded() {
        waitVisible(title);
        return this;
    }

    public String title() {
        return text(title);
    }

    @Step("Continue shopping")
    public CatalogScreen continueShopping() {
        scrollAndTap(continueShopping);
        return new CatalogScreen(driver).waitUntilLoaded();
    }
}
