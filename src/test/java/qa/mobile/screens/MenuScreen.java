package qa.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** Android: the side menu (drawer). iOS: the "More" screen. Same items, different widgets. */
public final class MenuScreen extends AppScreen {

    private final By webView = locator(androidText("WebView"), accessibilityId("Webview-menu-item"));

    /**
     * Android: "Log In" / "Log Out" item. iOS: the whole row is one accessibility element named "Login Button",
     * which hides the button inside it from Appium.
     */
    private final By logIn = locator(accessibilityId("Login Menu Item"), accessibilityId("Login Button"));

    public MenuScreen(AppiumDriver driver) {
        super(driver);
    }

    MenuScreen waitUntilLoaded() {
        waitVisible(webView);
        return this;
    }

    @Step("Menu: Log In")
    public LoginScreen openLogin() {
        tap(logIn);
        return new LoginScreen(driver).waitUntilLoaded();
    }

    @Step("Menu: WebView")
    public WebViewScreen openWebView() {
        tap(webView);
        return new WebViewScreen(driver).waitUntilLoaded();
    }
}
