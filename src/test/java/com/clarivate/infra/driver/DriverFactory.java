package com.clarivate.infra.driver;

import com.clarivate.infra.config.ExecutionConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

@Slf4j
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver(ExecutionConfig config) {
        String browser = config.getBrowser();
        log.info("Creating WebDriver for browser: {}", browser);

        return switch (browser) {
            case "chrome" -> {
                WebDriverManager.chromedriver().setup();
                log.debug("ChromeDriver setup complete");
                yield new ChromeDriver(buildChromeOptions());
            }
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                log.debug("FirefoxDriver setup complete");
                yield new FirefoxDriver(buildFirefoxOptions());
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                log.debug("EdgeDriver setup complete");
                yield new EdgeDriver();
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: '" + browser + "'. Allowed values: chrome, firefox, edge");
        };
    }

    private static ChromeOptions buildChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--no-sandbox");
        return options;
    }
}
