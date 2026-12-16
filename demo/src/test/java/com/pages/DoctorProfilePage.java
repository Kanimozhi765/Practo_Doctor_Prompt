package com.pages;

import com.parameters.PropertyReader;
import com.setup.BaseSteps;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public final class DoctorProfilePage extends BasePage {
    private final PropertyReader locators = new PropertyReader("PropertiesFiles/booking.properties");

    private By locator(String key) {
        return css(locators, key);
    }

    public void assertDoctor(String expectedName) {
        Assert.assertTrue(driver.getCurrentUrl().contains("/doctor/"), "Doctor profile URL must be displayed");
        Assert.assertEquals(visible(locator("profile.name.css")).getText().trim(), expectedName,
                "Profile heading must identify the selected search result");
    }

    public void selectAvailableSlot() {
        if (driver.findElements(locator("slots.css")).stream().noneMatch(WebElement::isDisplayed)) {
            click(locator("book.css"));
        }
        visible(locator("slots.css"));
        int windows = BaseSteps.CONFIG.positiveInt("slot.date.windows");
        for (int window = 0; window < windows; window++) {
            List<WebElement> slots = driver.findElements(locator("time.css"));
            if (!slots.isEmpty()) {
                click(slots.get(0));
                wait.until(ExpectedConditions.urlContains("/appointment/"));
                return;
            }
            List<WebElement> dates = driver.findElements(locator("date.css"));
            for (WebElement date : dates) {
                if (!date.findElements(locator("available.date.css")).isEmpty()) {
                    click(date);
                    click(visible(locator("time.css")));
                    wait.until(ExpectedConditions.urlContains("/appointment/"));
                    return;
                }
            }
            if (window + 1 < windows) {
                String previous = visible(locator("slots.css")).getText();
                click(locator("next.css"));
                wait.until(webDriver -> !webDriver.findElement(locator("slots.css")).getText().equals(previous));
            }
        }
        Assert.fail("No appointment slots found for the first doctor across " + windows
                + " date windows. Live availability is not controlled by this suite.");
    }
}
