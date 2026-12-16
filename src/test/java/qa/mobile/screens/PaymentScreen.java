package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import qa.mobile.data.TestData.Card;

/** Checkout, step 2. "Billing address is the same as shipping" is checked by default, so no billing form. */
public final class PaymentScreen extends AppScreen {

    private final By screen = locator(androidId("enterPaymentMethodTV"), accessibilityId("Payment-screen"));
    private final By holder = locator(androidId("nameET"), iosFieldWithPlaceholder("Maxim Winter"));
    private final By number = locator(androidId("cardNumberET"), iosFieldWithPlaceholder("3258 1265 7568 7896"));
    private final By expiry = locator(androidId("expirationDateET"), iosFieldWithPlaceholder("03/25"));
    private final By securityCode = locator(androidId("securityCodeET"), iosFieldWithPlaceholder("123"));
    private final By reviewOrder = locator(
            accessibilityId("Saves payment info and launches screen to review checkout data"),
            accessibilityId("Review Order"));

    public PaymentScreen(AppiumDriver driver) {
        super(driver);
    }

    PaymentScreen waitUntilLoaded() {
        waitVisible(screen);
        return this;
    }

    @Step("Enter the card")
    public ReviewOrderScreen enter(Card card) {
        scrollAndType(holder, card.holder());
        scrollAndType(number, card.number());
        scrollAndType(expiry, card.expiry());
        scrollAndType(securityCode, card.securityCode());
        hideKeyboard();
        scrollAndTap(reviewOrder);
        return new ReviewOrderScreen(driver).waitUntilLoaded();
    }
}
