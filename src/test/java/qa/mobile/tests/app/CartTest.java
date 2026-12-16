package qa.mobile.tests.app;

import org.testng.annotations.Test;
import qa.mobile.data.Product;
import qa.mobile.tests.Groups;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class CartTest extends BaseAppTest {

    @Test(groups = {Groups.REGRESSION, Groups.SMOKE}, description = "Add to cart updates the badge and the cart")
    public void addedProductIsInTheCart() {
        var details = catalog().openProduct(Product.BACKPACK).addToCart();

        int count = details.cartCount();
        assertThat(count).isEqualTo(1);
        if ("native".equals(System.getenv("DEMO_FAILURE_TARGET"))) {
            demonstrateCartFailure(count);
        }
        var cart = details.openCart();
        assertThat(cart.contains(Product.BACKPACK)).isTrue();
        assertThat(cart.totalItems()).isEqualTo(1);
        assertThat(cart.totalPrice()).isEqualByComparingTo(Product.BACKPACK.price());
    }

    @Test(groups = Groups.REGRESSION, description = "The quantity chosen on the product page goes to the cart")
    public void quantityFromProductPageGoesToTheCart() {
        var details = catalog().openProduct(Product.BACKPACK).increaseQuantity().increaseQuantity();
        assertThat(details.quantity()).isEqualTo(3);

        var cart = details.addToCart().openCart();

        assertThat(cart.totalItems()).isEqualTo(3);
        assertThat(cart.totalPrice()).isEqualByComparingTo(Product.BACKPACK.price().multiply(BigDecimal.valueOf(3)));
    }

    @Test(groups = Groups.REGRESSION, description = "Quantity 0 disables Add to cart")
    public void zeroQuantityCannotBeAdded() {
        var details = catalog().openProduct(Product.BACKPACK).decreaseQuantity();

        assertThat(details.quantity()).isZero();
        assertThat(details.canAddToCart()).isFalse();
    }

    @Test(groups = Groups.REGRESSION, description = "Plus in the cart increases the quantity and the total")
    public void quantityCanBeIncreasedInTheCart() {
        var cart = catalog().openProduct(Product.BACKPACK).addToCart().openCart()
                .increaseFirstItemQuantity();

        assertThat(cart.totalItems()).isEqualTo(2);
        assertThat(cart.totalPrice()).isEqualByComparingTo(Product.BACKPACK.price().multiply(BigDecimal.TWO));
    }

    @Test(groups = Groups.REGRESSION, description = "Removing the only item empties the cart")
    public void removingTheOnlyItemEmptiesTheCart() {
        var cart = catalog().openProduct(Product.BACKPACK).addToCart().openCart()
                .removeFirstItem();

        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.cartCount()).isZero();
    }
}
