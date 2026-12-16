package qa.mobile.tests.app;

import org.testng.annotations.Test;
import qa.mobile.data.Product;
import qa.mobile.tests.Groups;

import static org.assertj.core.api.Assertions.assertThat;
import static qa.mobile.data.TestData.ADDRESS;
import static qa.mobile.data.TestData.CARD;
import static qa.mobile.data.TestData.PASSWORD;
import static qa.mobile.data.TestData.USERNAME;

/** The main user journey: one long test on purpose, every step is a screen of the checkout. */
public class CheckoutTest extends BaseAppTest {

    @Test(groups = {Groups.REGRESSION, Groups.SMOKE}, description = "A guest buys a product, logging in on the way")
    public void guestBuysAProduct() {
        var complete = catalog()
                .openProduct(Product.BACKPACK)
                .addToCart()
                .openCart()
                .proceedToCheckout()
                .logInToCheckout(USERNAME, PASSWORD)
                .enter(ADDRESS)
                .enter(CARD)
                .placeOrder();

        assertThat(complete.title()).isEqualTo("Checkout Complete");
    }
}
