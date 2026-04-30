package com.clarivate.infra.tests;

import com.clarivate.infra.pages.GoogleSearchPage;
import com.clarivate.infra.support.BaseUiTest;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

@Slf4j
public class GoogleSearchResultCountTest extends BaseUiTest {

    @Test
    public void searchForSeleniumReturnsResults() {
        driver.get(config.getBaseUrl());
        log.info("Current URL after navigation: {}", driver.getCurrentUrl());
        log.info("Page title after navigation: {}", driver.getTitle());

        GoogleSearchPage searchPage = new GoogleSearchPage(
                driver, Duration.ofSeconds(config.getTimeoutSeconds()));

        searchPage.searchFor("selenium webdriver");
        log.info("Current URL after search: {}", driver.getCurrentUrl());
        log.info("Page title after search: {}", driver.getTitle());

        long count = searchPage.getResultCount();
        log.info("Search result count for 'selenium webdriver': {}", count);

        Assert.assertTrue(count > 0,
                "Expected a positive search result count but got: " + count);
    }
}
