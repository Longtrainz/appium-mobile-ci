package qa.mobile.web;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import qa.mobile.config.Config;

/** https://www.saucedemo.com — the login form of the Swag Labs demo shop. */
public final class LoginPage extends BasePage {

    private static final By USERNAME = dataTest("username");
    private static final By PASSWORD = dataTest("password");
    private static final By LOGIN_BUTTON = dataTest("login-button");
    private static final By ERROR = dataTest("error");

    public LoginPage(AppiumDriver driver) {
        super(driver);
    }

    @Step("Open the shop in the phone browser")
    public LoginPage open() {
        driver.get(Config.webUrl());
        waitVisible(USERNAME);
        return this;
    }

    @Step("Log in as {username}")
    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    @Step("Try to log in as '{username}'")
    public LoginPage submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        tap(LOGIN_BUTTON);
        return this;
    }

    public String error() {
        return text(ERROR);
    }
}
