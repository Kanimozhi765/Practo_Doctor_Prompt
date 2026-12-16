package com.pages;

import com.parameters.PropertyReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public final class DoctorSearchPage extends BasePage {
    private final PropertyReader locators = new PropertyReader("PropertiesFiles/doctorsearch.properties");

    private By locator(String key) {
        return css(locators, key);
    }

    public void search(String specialization, String locality) {
        fill(locator("location.css"), locality);
        clickMatching(locator("suggestion.css"), text -> text.equalsIgnoreCase(locality));
        fill(locator("specialization.css"), specialization);
        clickMatching(locator("suggestion.css"), text -> text.equalsIgnoreCase(specialization));
        resultsReady();
    }

    public void resultsReady() {
        wait.until(ExpectedConditions.urlContains("/search/doctors"));
        visible(locator("card.css"));
    }

    public void assertSpecialization(String specialization) {
        resultsReady();
        Assert.assertTrue(driver.getTitle().toLowerCase(Locale.ROOT)
                .contains(specialization.toLowerCase(Locale.ROOT)), "Search title should contain specialization");
        List<WebElement> cards = driver.findElements(locator("card.css"));
        Assert.assertFalse(cards.isEmpty(), "At least one real doctor result must be present");
        for (WebElement card : cards) {
            Assert.assertTrue(card.getText().toLowerCase(Locale.ROOT)
                    .contains(specialization.toLowerCase(Locale.ROOT)),
                    "Every displayed doctor card must include selected specialization: " + card.getText());
        }
    }

    public void assertLocality(String locality) {
        Assert.assertEquals(visible(locator("location.css")).getDomProperty("value"), locality,
                "Search box must retain the chosen locality");
        Assert.assertTrue(decodedUrl().contains("\"word\":\"" + locality + "\""),
                "Search request must include the selected locality");
        Assert.assertTrue(driver.getTitle().toLowerCase(Locale.ROOT).contains(locality.toLowerCase(Locale.ROOT)),
                "Result page title must identify the selected locality");
        Assert.assertFalse(driver.findElements(locator("card.css")).isEmpty(),
                "Locality search must produce doctor results");
    }

    public void gender(String gender) {
        String previousUrl = driver.getCurrentUrl();
        click(locator("gender.selected.css"));
        clickMatching(locator("gender.option.css"), text -> text.equalsIgnoreCase(gender + " Doctor"));
        wait.until(webDriver -> !webDriver.getCurrentUrl().equals(previousUrl));
        resultsReady();
    }

    public void assertGender(String gender) {
        Assert.assertEquals(visible(locator("gender.selected.css")).getText().trim(), gender + " Doctor",
                "Selected gender must be visible in the filter");
        Assert.assertTrue(decodedUrl().contains("filters[doctor_gender][]=" + gender.toLowerCase(Locale.ROOT)),
                "Server-side search request must contain the exact gender filter");
        Assert.assertFalse(driver.findElements(locator("card.css")).isEmpty(),
                "Filtered results must not be empty");
    }

    public void sort(String option) {
        String previousUrl = driver.getCurrentUrl();
        click(locator("sort.selected.css"));
        clickMatching(locator("sort.option.css"), text -> text.equalsIgnoreCase(option));
        wait.until(webDriver -> !webDriver.getCurrentUrl().equals(previousUrl));
        resultsReady();
        Assert.assertEquals(visible(locator("sort.selected.css")).getText().trim(), option,
                "Selected sort option must remain visible");
    }

    public List<Integer> fees() {
        List<WebElement> cards = driver.findElements(locator("card.css"));
        Assert.assertTrue(cards.size() >= 2, "Sorting requires at least two doctor cards");
        List<Integer> fees = new ArrayList<>();
        for (WebElement card : cards) {
            List<WebElement> amounts = card.findElements(locator("fee.css"));
            Assert.assertEquals(amounts.size(), 1, "Each card must expose exactly one consultation fee");
            fees.add(parseFee(amounts.get(0).getText()));
        }
        return List.copyOf(fees);
    }

    public static int parseFee(String text) {
        String normalized = text.replace("\u20b9", "").replace(",", "").trim();
        if (!normalized.matches("\\d+")) {
            throw new IllegalArgumentException("Unrecognized consultation fee: " + text);
        }
        return Integer.parseInt(normalized);
    }

    public static boolean descending(List<Integer> fees) {
        if (fees.size() < 2) {
            throw new IllegalArgumentException("At least two fees are required to verify sorting");
        }
        for (int index = 1; index < fees.size(); index++) {
            if (fees.get(index - 1) < fees.get(index)) {
                return false;
            }
        }
        return true;
    }

    public String openFirstProfile() {
        WebElement card = visible(locator("card.css"));
        String name = card.findElement(locator("doctor.name.css")).getText();
        String originalUrl = driver.getCurrentUrl();
        Set<String> originalWindows = driver.getWindowHandles();
        click(card.findElement(locator("profile.link.css")));
        wait.until(webDriver -> webDriver.getWindowHandles().size() > originalWindows.size()
                || !webDriver.getCurrentUrl().equals(originalUrl));
        for (String handle : driver.getWindowHandles()) {
            if (!originalWindows.contains(handle)) {
                driver.switchTo().window(handle);
                break;
            }
        }
        wait.until(ExpectedConditions.urlContains("/doctor/"));
        return name;
    }
}
