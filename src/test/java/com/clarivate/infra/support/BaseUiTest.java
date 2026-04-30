package com.clarivate.infra.support;

import com.clarivate.infra.config.ExecutionConfig;
import com.clarivate.infra.driver.DriverFactory;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

@Slf4j
public abstract class BaseUiTest {

    protected WebDriver driver;
    protected ExecutionConfig config;

    @BeforeMethod
    public void setUp() {
        config = new ExecutionConfig();
        log.info("Starting test with browser: {}, baseUrl: {}", config.getBrowser(), config.getBaseUrl());
        driver = DriverFactory.createDriver(config);
        log.info("WebDriver session created");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            log.info("Quitting WebDriver session");
            driver.quit();
            driver = null;
            log.info("WebDriver session closed");
        }
    }
}
