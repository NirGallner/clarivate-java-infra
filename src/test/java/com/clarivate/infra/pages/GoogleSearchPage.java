package com.clarivate.infra.pages;

import com.clarivate.infra.support.ResultCountParser;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

@Slf4j
public class GoogleSearchPage {

    private static final By SEARCH_INPUT = By.name("q");
    private static final By RESULT_STATS = By.id("result-stats");
    private static final By RESULT_STATS_ALT = By.cssSelector("#result-stats, [data-result-stats]");
    private static final By CONSENT_ACCEPT_BUTTON = By.cssSelector(
            "button[id='L2AGLb'], form[action*='consent'] button, button[jsname='V67aGc']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public GoogleSearchPage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public void searchFor(String query) {
        dismissConsentDialogIfPresent();
        log.debug("Waiting for search input to be ready");
        var input = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));
        log.debug("Typing query: {}", query);
        input.clear();
        input.sendKeys(query);
        log.debug("Submitting search");
        input.submit();
        log.debug("Search submitted, waiting for results page to load");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("search")));
    }

    public long getResultCount() {
        log.debug("Waiting for result stats element");
        var statsElement = wait.until(ExpectedConditions.visibilityOfElementLocated(RESULT_STATS));
        String rawText = statsElement.getText();
        log.debug("Raw result stats text: {}", rawText);
        long count = ResultCountParser.parse(rawText);
        log.debug("Parsed result count: {}", count);
        return count;
    }

    private void dismissConsentDialogIfPresent() {
        try {
            List<org.openqa.selenium.WebElement> buttons = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(4))
                    .pollingEvery(Duration.ofMillis(500))
                    .ignoring(NoSuchElementException.class)
                    .until(d -> {
                        var found = d.findElements(CONSENT_ACCEPT_BUTTON);
                        return found.isEmpty() ? null : found;
                    });
            if (buttons != null && !buttons.isEmpty()) {
                log.debug("Consent dialog detected, dismissing");
                buttons.get(0).click();
            }
        } catch (Exception e) {
            log.debug("No consent dialog present or unable to dismiss: {}", e.getMessage());
        }
    }
}
