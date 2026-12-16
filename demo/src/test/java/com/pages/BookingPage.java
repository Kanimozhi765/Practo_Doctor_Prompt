package com.pages;

import com.parameters.PropertyReader;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public final class BookingPage extends BasePage {
    private final PropertyReader locators = new PropertyReader("PropertiesFiles/booking.properties");
    private String bookingUrl;
    private String errorText;

    private By locator(String key) {
        return css(locators, key);
    }

    private By continueButton() {
        return By.xpath(locators.get("continue.xpath"));
    }

    public void assertMobilePage() {
        wait.until(ExpectedConditions.urlContains("/appointment/"));
        Assert.assertTrue(visible(locator("mobile.css")).isDisplayed(), "Mobile number input must be visible");
        Assert.assertTrue(visible(continueButton()).isDisplayed(), "Continue booking control must be visible");
        bookingUrl = driver.getCurrentUrl();
    }

    public void enterInvalid(String number) {
        if (!number.matches("\\d{1,9}")) {
            throw new IllegalArgumentException(
                    "Safety guard: negative booking tests accept only incomplete mobile numbers (1-9 digits)");
        }
        fill(locator("mobile.css"), number);
    }

    public void continueBooking() {
        click(continueButton());
    }

    public void assertError(String expected) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator("accounts.frame.css")));
        try {
            errorText = wait.until(webDriver -> webDriver.findElements(locator("error.css")).stream()
                    .filter(element -> element.isDisplayed() && element.getText().contains(expected))
                    .map(element -> element.getText()).findFirst().orElse(null));
            Assert.assertTrue(errorText.contains(expected), "Invalid number error must be visible: " + expected);
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    public void assertGuidance(String national, String international) {
        Assert.assertNotNull(errorText, "Read and validate the visible error before checking guidance");
        String compact = errorText.replaceAll("\\s+", "");
        Assert.assertTrue(compact.contains(national.replaceAll("\\s+", "")),
                "National-number guidance must be shown; actual error: " + errorText);
        Assert.assertTrue(compact.contains(international.replaceAll("\\s+", "")),
                "International-number guidance must be shown; actual error: " + errorText);
    }

    public void assertBlocked() {
        Assert.assertNotNull(errorText, "A visible invalid-number error must block the booking journey");
        Assert.assertEquals(driver.getCurrentUrl(), bookingUrl,
                "Invalid mobile number must not navigate to a booking confirmation");
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator("accounts.frame.css")));
        try {
            Assert.assertFalse(driver.findElements(By.cssSelector("input")).isEmpty(),
                    "Verification form must remain open rather than confirming an appointment");
            Assert.assertTrue(driver.findElement(By.tagName("body")).getText().contains(errorText),
                    "Validation error must remain visible after submission");
        } finally {
            driver.switchTo().defaultContent();
        }
    }
}
