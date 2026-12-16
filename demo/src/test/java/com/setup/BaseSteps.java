package com.setup;

import com.parameters.PropertyReader;
import java.time.Duration;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BaseSteps {
    private static final Logger LOG = LoggerFactory.getLogger(BaseSteps.class);
    private static final ThreadLocal<WebDriver> DRIVERS = new ThreadLocal<>();
    public static final PropertyReader CONFIG = new PropertyReader("PropertiesFiles/practo.properties");

    private BaseSteps() { }

    public static void start() {
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            throw new IllegalArgumentException("Headless execution is prohibited for this suite.");
        }
        if (DRIVERS.get() != null) {
            throw new IllegalStateException("A browser is already bound to this scenario thread");
        }
        String browser = CONFIG.get("browser");
        LOG.info("Starting visible {} browser", browser);
        WebDriver driver;
        switch (browser.toLowerCase(java.util.Locale.ROOT)) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.setPageLoadStrategy(PageLoadStrategy.EAGER);
                options.addArguments("--start-maximized", "--disable-notifications");
                driver = new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.setPageLoadStrategy(PageLoadStrategy.EAGER);
                options.addArguments("--start-maximized", "--disable-notifications");
                driver = new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        DRIVERS.set(driver);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(CONFIG.positiveInt("page.load.seconds")));
        driver.manage().window().maximize();
    }

    public static WebDriver driver() {
        WebDriver driver = DRIVERS.get();
        if (driver == null) {
            throw new IllegalStateException("No browser initialized on the current scenario thread");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVERS.get() != null;
    }

    public static void stop() {
        WebDriver driver = DRIVERS.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVERS.remove();
        }
    }
}
