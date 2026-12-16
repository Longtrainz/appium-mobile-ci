package qa.mobile.tests.app;

import org.testng.annotations.Test;
import qa.mobile.data.Product;
import qa.mobile.screens.CatalogScreen.Sort;
import qa.mobile.tests.Groups;

import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;

public class CatalogTest extends BaseAppTest {

    @Test(groups = {Groups.REGRESSION, Groups.SMOKE}, description = "The catalog shows products, A to Z by default")
    public void catalogShowsProductsSortedByName() {
        var names = catalog().visibleProductNames();

        assertThat(names).isNotEmpty().first().isEqualTo(Product.BACKPACK.name().value());
        assertThat(names).isSortedAccordingTo(Comparator.naturalOrder());
    }

    @Test(groups = Groups.REGRESSION, description = "Sorting by name Z to A")
    public void productsCanBeSortedByNameDescending() {
        var names = catalog().sortBy(Sort.NAME_DESCENDING).visibleProductNames();

        assertThat(names).isSortedAccordingTo(Comparator.reverseOrder());
        assertThat(names).doesNotContain(Product.BACKPACK.name().value());
    }

    @Test(groups = Groups.REGRESSION, description = "The last product is reachable by scrolling")
    public void lastProductIsReachableByScrolling() {
        assertThat(catalog().scrollToProduct(Product.LAST_IN_CATALOG)).isTrue();
    }

    @Test(groups = Groups.REGRESSION, description = "A product opens with its price")
    public void productOpensWithItsPrice() {
        var details = catalog().openProduct(Product.BACKPACK_ORANGE);

        assertThat(details.isShowing(Product.BACKPACK_ORANGE)).isTrue();
        assertThat(details.price()).isEqualByComparingTo(Product.BACKPACK_ORANGE.price());
    }
}
