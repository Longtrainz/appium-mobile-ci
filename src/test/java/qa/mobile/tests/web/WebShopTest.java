package qa.mobile.tests.web;

import org.testng.annotations.Test;
import qa.mobile.tests.Groups;
import qa.mobile.web.LoginPage;

import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * www.saucedemo.com in the phone browser. The same Selenium code as on desktop: only the session is different.
 * What is mobile-specific here: the responsive layout, the native picker of &lt;select&gt;, the on-screen keyboard.
 */
public class WebShopTest extends BaseWebTest {

    private static final String PASSWORD = "secret_sauce";

    @Test(groups = {Groups.WEB, Groups.SMOKE}, description = "A standard user logs in and sees the products")
    public void standardUserSeesProducts() {
        var inventory = new LoginPage(driver).open().loginAs("standard_user", PASSWORD);

        assertThat(inventory.title()).isEqualTo("Products");
        assertThat(inventory.productNames()).hasSize(6).contains("Sauce Labs Backpack");
    }

    @Test(groups = Groups.WEB, description = "A locked out user gets an error and stays on the login page")
    public void lockedOutUserCannotLogIn() {
        var login = new LoginPage(driver).open().submit("locked_out_user", PASSWORD);

        assertThat(login.error()).isEqualTo("Epic sadface: Sorry, this user has been locked out.");
    }

    @Test(groups = Groups.WEB, description = "Sorting by price from low to high")
    public void productsCanBeSortedByPrice() {
        var inventory = new LoginPage(driver).open().loginAs("standard_user", PASSWORD)
                .sortBy("Price (low to high)");

        List<Double> prices = inventory.productPrices().stream()
                .map(price -> Double.parseDouble(price.replace("$", "")))
                .toList();
        assertThat(prices).isSortedAccordingTo(Comparator.naturalOrder());
    }

    @Test(groups = {Groups.WEB, Groups.SMOKE}, description = "A product added to the cart is shown in the cart")
    public void addedProductIsInTheCart() {
        var inventory = new LoginPage(driver).open().loginAs("standard_user", PASSWORD)
                .addToCart("Sauce Labs Backpack");

        int count = inventory.cartCount();
        assertThat(count).isEqualTo(1);
        if ("web".equals(System.getenv("DEMO_FAILURE_TARGET"))) {
            demonstrateCartFailure(count);
        }
        assertThat(inventory.openCart().productNames()).containsExactly("Sauce Labs Backpack");
    }
}
