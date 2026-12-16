package qa.mobile.data;

import java.math.BigDecimal;

/**
 * A product of the demo app. The two apps were written by different teams, so names differ:
 * Android "Sauce Labs Backpack (orange)", iOS "Sauce Labs Backpack - Orange".
 */
public record Product(OnPlatform name, BigDecimal price) {

    /** The first product of the catalog (name ascending) on both platforms. */
    public static final Product BACKPACK = new Product(
            new OnPlatform("Sauce Labs Backpack", "Sauce Labs Backpack - Black"), new BigDecimal("29.99"));

    /**
     * Opens without a crash on Android: the Android app crashes when a product at list position 1 or 6+ is opened
     * (a bug in ProductCatalogFragment). Position 2 is safe.
     */
    public static final Product BACKPACK_ORANGE = new Product(
            new OnPlatform("Sauce Labs Backpack (orange)", "Sauce Labs Backpack - Orange"), new BigDecimal("29.99"));

    /** The last product of the catalog (name ascending): needs scrolling. Do not open it on Android (crash). */
    public static final Product LAST_IN_CATALOG = new Product(
            new OnPlatform("Test.allTheThings() T-Shirt (yellow)", "Test.allTheThings() T-Shirt - Yellow"),
            new BigDecimal("15.99"));

    @Override
    public String toString() {
        return name.value();
    }
}
