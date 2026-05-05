package id.rika.stockbit.web.pages;

import id.rika.stockbit.utils.AppSession;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BibitExplorePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By exploreTab = By.cssSelector("[data-testid='tabbar-explore']");
    private final By reksaDanaCategory = By.cssSelector("[data-testid='main-explore-action-investment-mutual_fund-explore']");
    private final By searchWrapper = By.cssSelector(".ExploreReksadanaPage_search__5y2PJ");
    private final By searchInput = By.cssSelector("input.custom-input-search");
    private final By searchResults = By.cssSelector("[data-testid^='search-action-company-']");

    public BibitExplorePage() {
        this.driver = AppSession.browser();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void navigateToExplore() {
        driver.get("https://app.bibit.id/explore");
        try { Thread.sleep(5000); } catch (Exception ignored) {}

        // Handle PIN jika muncul
        handlePin();
        try { Thread.sleep(2000); } catch (Exception ignored) {}

        System.out.println("[BibitExplore] URL: " + driver.getCurrentUrl());
    }
    public void clickReksaDana() {
        WebElement category = wait.until(ExpectedConditions.elementToBeClickable(reksaDanaCategory));
        category.click();
        try { Thread.sleep(3000); } catch (Exception ignored) {}
    }

    private void handlePin() {
        try {
            java.util.List<WebElement> pinPad =
                    driver.findElements(By.cssSelector("[data-testid='num-1']"));
            if (!pinPad.isEmpty()) {
                System.out.println("[BibitExplore] PIN detected, entering...");
                String pin = id.rika.stockbit.utils.TestConfig.get("web.bibit.pin");
                WebDriverWait pinWait = new WebDriverWait(driver, Duration.ofSeconds(10));
                for (char digit : pin.toCharArray()) {
                    WebElement numPad = pinWait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("[data-testid='num-" + digit + "']")));
                    numPad.click();
                    try { Thread.sleep(200); } catch (Exception ignored) {}
                }
                try {
                    driver.findElement(
                            By.xpath("//button[@data-content='Lanjut']")).click();
                    try { Thread.sleep(3000); } catch (Exception ignored) {}
                    System.out.println("[BibitExplore] PIN entered.");
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    public void openSearch() {
        WebElement search = wait.until(ExpectedConditions.elementToBeClickable(searchWrapper));
        search.click();
        try { Thread.sleep(1000); } catch (Exception ignored) {}
    }

    public void typeSearchKeyword(String keyword) {
        // Step 1: Klik Reksa Dana category
        try {
            clickReksaDana();
            try { Thread.sleep(3000); } catch (Exception ignored) {}
            System.out.println("[BibitExplore] Reksa Dana clicked.");
        } catch (Exception e) {
            System.out.println("[BibitExplore] Skip clickReksaDana: " + e.getMessage());
        }

        // Step 2: Klik search wrapper
        try {
            openSearch();
            try { Thread.sleep(2000); } catch (Exception ignored) {}
            System.out.println("[BibitExplore] Search opened.");
        } catch (Exception e) {
            System.out.println("[BibitExplore] Skip openSearch: " + e.getMessage());
        }

        // Step 3: Ketik keyword
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
        try { Thread.sleep(5000); } catch (Exception ignored) {}
        System.out.println("[BibitExplore] Searched: " + keyword);
    }

    public boolean resultsLoaded() {
        try {
            // Tunggu sebentar dulu
            try { Thread.sleep(3000); } catch (Exception ignored) {}

            // Coba berbagai selector
            String[] selectors = {
                    "[data-testid^='search-action-company-']",
                    "[data-testid^='search-action-']",
                    "[data-testid^='search-result-']",
                    ".search-result-item",
                    "[class*='SearchResult']",
                    "[class*='search-result']",
                    "[class*='ExploreReksadana'] [class*='item']"
            };

            for (String sel : selectors) {
                java.util.List<WebElement> results = driver.findElements(By.cssSelector(sel));
                if (!results.isEmpty()) {
                    System.out.println("[BibitExplore] Results found with: " + sel + " count: " + results.size());
                    return true;
                }
            }

            // Print page source snippet untuk debug
            System.out.println("[BibitExplore] URL saat check: " + driver.getCurrentUrl());
            return false;
        } catch (Exception e) { return false; }
    }

    public boolean anyResultContains(String keyword) {
        List<WebElement> results = driver.findElements(searchResults);
        return results.stream().anyMatch(el -> {
            try { return el.getText().toLowerCase().contains(keyword.toLowerCase()); }
            catch (Exception e) { return false; }
        });
    }

    public int resultCount() {
        return driver.findElements(searchResults).size();
    }

    public void goBackFromSearch() {
        try {
            WebElement backBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-testid='back-btn']")));
            backBtn.click();
            try { Thread.sleep(2000); } catch (Exception ignored) {}
        } catch (Exception e) {
            System.out.println("[BibitExplore] No back button found.");
        }
    }
}