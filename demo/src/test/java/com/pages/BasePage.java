package com.pages;

import com.parameters.PropertyReader;
import com.setup.BaseSteps;
import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected final WebDriver driver = BaseSteps.driver();
    protected final WebDriverWait wait = new WebDriverWait(driver,
            Duration.ofSeconds(BaseSteps.CONFIG.positiveInt("wait.seconds")));

    protected By css(PropertyReader properties, String key) {
        return By.cssSelector(properties.get(key));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void pageReady() {
        wait.until(webDriver -> "complete".equals(
                ((JavascriptExecutor) webDriver).executeScript("return document.readyState")));
    }

    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        click(element);
    }

    protected void click(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center',inline:'nearest'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    protected void fill(By locator, String value) {
        WebElement input = visible(locator);
        input.click();
        input.clear();
        input.sendKeys(value);
    }

    protected void clickMatching(By locator, Function<String, Boolean> match) {
        wait.ignoring(StaleElementReferenceException.class).until(webDriver -> {
            List<WebElement> elements = webDriver.findElements(locator);
            for (WebElement element : elements) {
                if (element.isDisplayed() && match.apply(element.getText().trim())) {
                    click(element);
                    return true;
                }
            }
            return false;
        });
    }

    protected String decodedUrl() {
        return java.net.URLDecoder.decode(driver.getCurrentUrl(), java.nio.charset.StandardCharsets.UTF_8);
    }
}
