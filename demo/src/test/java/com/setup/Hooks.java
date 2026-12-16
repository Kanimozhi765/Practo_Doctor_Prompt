package com.setup;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Hooks {
    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);
    private int step;

    @Before
    public void before(Scenario scenario) {
        LOG.info("Scenario: {}", scenario.getName());
        BaseSteps.start();
    }

    @AfterStep
    public void afterStep(Scenario scenario) throws IOException {
        capture(scenario, String.format("%02d-%s", ++step, scenario.isFailed() ? "FAILED" : "step"));
    }

    @After
    public void after(Scenario scenario) throws IOException {
        try {
            capture(scenario, scenario.getStatus().name());
        } finally {
            BaseSteps.stop();
        }
    }

    private void capture(Scenario scenario, String stage) throws IOException {
        if (!BaseSteps.hasDriver()) {
            return;
        }
        byte[] image;
        try {
            image = ((TakesScreenshot) BaseSteps.driver()).getScreenshotAs(OutputType.BYTES);
        } catch (WebDriverException exception) {
            LOG.error("Screenshot capture failed for {}", scenario.getName(), exception);
            scenario.log("Screenshot capture failed: " + exception.getMessage());
            if (!scenario.isFailed()) {
                throw exception;
            }
            return;
        }
        Path directory = Path.of(BaseSteps.CONFIG.get("screenshot.directory"));
        Files.createDirectories(directory);
        String name = scenario.getName().replaceAll("[^a-zA-Z0-9-]", "_");
        Path file = directory.resolve(name + "-" + stage + "-" + UUID.randomUUID() + ".png");
        Files.write(file, image);
        scenario.attach(image, "image/png", stage);
        scenario.log("Screenshot: " + file.toAbsolutePath());
        if (scenario.isFailed()) {
            Files.writeString(directory.resolve(file.getFileName().toString().replace(".png", ".html")),
                    BaseSteps.driver().getPageSource());
        }
    }
}
