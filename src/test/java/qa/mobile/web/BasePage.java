package qa.mobile.web;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.mobile.config.Config;

import java.util.List;

/**
 * Base class of web pages opened in the phone browser (Chrome on Android, Safari on iOS).
 * Compare with {@link qa.mobile.screens.BaseScreen}: here it is plain Selenium — CSS selectors, the same waits —
 * and one locator works on both platforms, because both browsers render the same HTML.
 */
public abstract class BasePage {

    protected final AppiumDriver driver;
    private final WebDriverWait wait;

    protected BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout());
    }

    /** Locator by the data-test attribute that the site sets for tests. */
    protected static By dataTest(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }

    protected WebElement waitVisible(By locator) {
        return wait.withMessage(locator + " is visible")
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        wait.withMessage(locator + " is clickable")
                .until(ExpectedConditions.elementToBeClickable(locator))
                .click();
    }

    protected void type(By locator, String value) {
        var field = waitVisible(locator);
        field.clear();
        field.sendKeys(value);
    }

    protected String text(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected List<String> texts(By locator) {
        waitVisible(locator);
        return driver.findElements(locator).stream().map(element -> element.getText().trim()).toList();
    }

    protected boolean isDisplayed(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }
}
