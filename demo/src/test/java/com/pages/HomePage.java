package com.pages;

import com.setup.BaseSteps;
import java.net.URI;
import org.openqa.selenium.By;

public final class HomePage extends BasePage {
    public void open() {
        driver.get(BaseSteps.CONFIG.get("base.url"));
        pageReady();
        visible(By.cssSelector("input[data-qa-id='omni-searchbox-locality']"));
    }

    public void findDoctors() {
        String doctorsUrl = URI.create(BaseSteps.CONFIG.get("base.url"))
                .resolve(BaseSteps.CONFIG.get("doctors.path")).toString();
        clickMatching(By.cssSelector("a[href='"
                + doctorsUrl
                + "']"), text -> text.contains("Find Doctors"));
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlToBe(doctorsUrl));
        pageReady();
        visible(By.cssSelector("input[data-qa-id='omni-searchbox-locality']"));
    }
}
