package qa.mobile.tests.app;

import org.openqa.selenium.By;
import org.testng.annotations.Test;
import qa.mobile.config.Platform;
import qa.mobile.tests.Groups;

import static org.assertj.core.api.Assertions.assertThat;

/** A web page inside the native app: switching between the NATIVE_APP and WEBVIEW contexts. */
public class WebViewTest extends BaseAppTest {

    @Test(groups = Groups.REGRESSION, description = "An invalid URL is rejected")
    public void invalidUrlIsRejected() {
        onlyOn(Platform.ANDROID, "the iOS app does not validate the URL");

        var webView = catalog().openMenu().openWebView().goTo("not a url");

        assertThat(webView.urlError()).isEqualTo("Please provide a correct https url.");
    }

    @Test(groups = Groups.REGRESSION, description = "The page opens inside the app and is readable as HTML")
    public void pageOpensInsideTheApp() {
        onlyOn(Platform.ANDROID, "the iOS app does not make its WKWebView inspectable");

        var webView = catalog().openMenu().openWebView().goTo("https://www.saucedemo.com");

        // Inside the WebView the driver works like Selenium: CSS selectors, page title
        String loginButton = webView.insideWebPage(driver ->
                driver.findElement(By.cssSelector("[data-test='login-button']")).getAttribute("value"));
        assertThat(loginButton).isEqualTo("Login");
    }
}
