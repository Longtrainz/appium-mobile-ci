package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import qa.mobile.data.TestData.Address;

/** Checkout, step 1. iOS fields have no identifiers: they are found by their placeholders. */
public final class ShippingAddressScreen extends AppScreen {

    private final By screen = locator(androidId("enterShippingAddressTV"), accessibilityId("ShippingAddress-screen"));
    private final By fullName = locator(androidId("fullNameET"), iosFieldWithPlaceholder("Rebecca Winter"));
    private final By line1 = locator(androidId("address1ET"), iosFieldWithPlaceholder("Mandorley 112"));
    private final By city = locator(androidId("cityET"), iosFieldWithPlaceholder("Truro"));
    private final By zip = locator(androidId("zipET"), iosFieldWithPlaceholder("89750"));
    private final By country = locator(androidId("countryET"), iosFieldWithPlaceholder("United Kingdom"));
    private final By toPayment = locator(accessibilityId("Saves user info for checkout"), accessibilityId("To Payment"));

    public ShippingAddressScreen(AppiumDriver driver) {
        super(driver);
    }

    ShippingAddressScreen waitUntilLoaded() {
        waitVisible(screen);
        return this;
    }

    @Step("Enter the shipping address")
    public PaymentScreen enter(Address address) {
        scrollAndType(fullName, address.fullName());
        scrollAndType(line1, address.line1());
        scrollAndType(city, address.city());
        scrollAndType(zip, address.zip());
        scrollAndType(country, address.country());
        hideKeyboard();
        scrollAndTap(toPayment);
        return new PaymentScreen(driver).waitUntilLoaded();
    }
}
