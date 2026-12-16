package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.util.function.Function;

/**
 * A hybrid screen: a native form that opens a web page inside the app (WebView).
 * Native elements are found in the NATIVE_APP context; the HTML inside the WebView only in the WEBVIEW_... context,
 * where the driver works like Selenium in a browser.
 */
public final class WebViewScreen extends AppScreen {

    private static final String NATIVE = "NATIVE_APP";

    private final By url = locator(androidId("urlET"), iosFieldWithPlaceholder("https://www.website.com"));
    private final By goToSite = locator(accessibilityId("Tap to view content of given url"),
            accessibilityId("Go To Site"));
    /** Android only: the iOS app does not validate the URL. */
    private final By urlError = androidId("urlErrorTV");

    public WebViewScreen(AppiumDriver driver) {
        super(driver);
    }

    WebViewScreen waitUntilLoaded() {
        waitVisible(url);
        return this;
    }

    @Step("Go to {address}")
    public WebViewScreen goTo(String address) {
        type(url, address);
        hideKeyboard();
        tap(goToSite);
        return this;
    }

    public String urlError() {
        return text(urlError);
    }

    /**
     * Switches into the web page, reads it with the given function and switches back.
     * Android needs a debuggable WebView (the demo app is a debug build) and Chromedriver: start Appium with
     * {@code --allow-insecure=uiautomator2:chromedriver_autodownload}. iOS needs WKWebView.isInspectable = true,
     * which this app does not set — so on iOS there is no web context.
     */
    @Step("Read the page inside the WebView")
    public <T> T insideWebPage(Function<AppiumDriver, T> read) {
        var contexts = (SupportsContextSwitching) driver;
        waitUntil(() -> webContext(contexts) != null, "a WEBVIEW context appears");
        contexts.context(webContext(contexts));
        try {
            waitUntil(() -> !driver.getTitle().isBlank(), "the page has a title");
            return read.apply(driver);
        } finally {
            contexts.context(NATIVE);
        }
    }

    private static String webContext(SupportsContextSwitching contexts) {
        return contexts.getContextHandles().stream()
                .filter(name -> name.startsWith("WEBVIEW"))
                .findFirst()
                .orElse(null);
    }
}
