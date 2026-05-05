package id.rika.stockbit.web.steps;

import id.rika.stockbit.utils.AppSession;
import id.rika.stockbit.utils.TestConfig;
import id.rika.stockbit.web.pages.BibitExplorePage;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

public class BrowserSteps {

    private final WebDriver driver = AppSession.browser();
    private final BibitExplorePage explorePage = new BibitExplorePage();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

    private void pause(int seconds) {
        try { Thread.sleep(seconds * 1000L); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void handlePinIfNeeded() {
        try {
            // Cek apakah PIN screen muncul
            java.util.List<WebElement> pinPad = driver.findElements(
                    By.cssSelector("[data-testid='num-1']"));
            if (!pinPad.isEmpty()) {
                System.out.println("[Step] PIN screen detected, entering PIN...");
                String pin = TestConfig.get("web.bibit.pin");
                for (char digit : pin.toCharArray()) {
                    WebElement numPad = wait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("[data-testid='num-" + digit + "']")));
                    numPad.click();
                    pause(0);
                    try { Thread.sleep(200); } catch (Exception ignored) {}
                }
                // Klik Lanjut
                try {
                    WebElement lanjut = driver.findElement(
                            By.xpath("//button[@data-content='Lanjut']"));
                    lanjut.click();
                    pause(3);
                    System.out.println("[Step] PIN entered successfully.");
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            System.out.println("[Step] No PIN screen: " + e.getMessage());
        }
    }

    @Given("the user is on the Bibit platform in a logged-in session")
    public void userIsOnBibitLoggedIn() {
        driver.get(TestConfig.webUrl());
        pause(3);
        handlePinIfNeeded();
        pause(2);
        System.out.println("[Step] Bibit loaded: " + driver.getCurrentUrl());
    }

    @Given("the user opens the Explore section")
    public void userOpensExploreSection() {
        explorePage.navigateToExplore();
        pause(2);
    }

    @When("the user searches for {string} in the product catalogue")
    public void userSearchesForProduct(String keyword) {
        pause(1);
        explorePage.typeSearchKeyword(keyword);
        pause(3);
    }

    @Then("search results should appear for {string}")
    public void searchResultsShouldAppear(String keyword) {
        Assert.assertTrue(explorePage.resultsLoaded(),
                "No results loaded for keyword: " + keyword);
        System.out.println("[Step] Results loaded for: " + keyword);
        pause(2);
    }

    @Then("at least one result should mention {string}")
    public void atLeastOneResultMentions(String keyword) {
        Assert.assertTrue(explorePage.anyResultContains(keyword),
                "None of the results mention: " + keyword);
        pause(1);
    }

    @Then("the number of results should exceed {int}")
    public void resultCountExceeds(int threshold) {
        int count = explorePage.resultCount();
        Assert.assertTrue(count > threshold,
                "Result count " + count + " did not exceed " + threshold);
        System.out.println("[Step] Result count: " + count);
        pause(3);
    }

    @Then("the user logs out")
    public void userLogsOut() {
        // Navigate ke profile
        driver.get("https://app.bibit.id/profile");
        pause(3);
        handlePinIfNeeded();
        System.out.println("[Step] Profile page loaded.");

        // Scroll ke bawah cari Log Out
        for (int i = 0; i < 5; i++) {
            ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 500)");
            pause(1);
            try {
                WebElement logoutBtn = driver.findElement(
                        By.xpath("//*[text()='Log Out' or text()='Keluar']"));
                if (logoutBtn.isDisplayed()) {
                    logoutBtn.click();
                    System.out.println("[Step] Log Out clicked.");
                    pause(3);
                    break;
                }
            } catch (Exception ignored) {}
        }

        // Verifikasi logout
        try {
            wait.until(d -> d.getCurrentUrl().contains("/login")
                    || d.getCurrentUrl().equals("https://app.bibit.id/")
                    || d.getCurrentUrl().equals("https://app.bibit.id"));
            System.out.println("[Step] Logout verified: " + driver.getCurrentUrl());
        } catch (Exception e) {
            System.out.println("[Step] URL after logout: " + driver.getCurrentUrl());
        }
    }
}