package id.rika.stockbit.android.pages;

import id.rika.stockbit.utils.AppSession;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CatalogScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='Product Title']")
    private List<WebElement> listItemNames;

    @AndroidFindBy(xpath = "//android.widget.TextView[@content-desc='Product Price']")
    private List<WebElement> listItemPrices;

    // Sort button
    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/sortIV")
    private WebElement btnSortFilter;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Name - Descending']")
    private WebElement optionNameDesc;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Price - Ascending']")
    private WebElement optionPriceAsc;

    public CatalogScreen() {
        this.driver = AppSession.mobile();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public boolean isVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(listItemNames));
            return !listItemNames.isEmpty();
        } catch (Exception e) { return false; }
    }

    public void openItem(String name) {
        String xpath = "//android.widget.TextView[@resource-id='com.saucelabs.mydemoapp.android:id/titleTV' and @text='" + name + "']/..";
        wait.until(ExpectedConditions.elementToBeClickable(
                org.openqa.selenium.By.xpath(xpath)));
        driver.findElement(org.openqa.selenium.By.xpath(xpath)).click();
        System.out.println("[Catalog] Clicked item: " + name);
    }

    public void applySortNameDescending() {
        btnSortFilter.click();
        wait.until(ExpectedConditions.visibilityOf(optionNameDesc));
        optionNameDesc.click();
    }

    public void applySortPriceAscending() {
        btnSortFilter.click();
        wait.until(ExpectedConditions.visibilityOf(optionPriceAsc));
        optionPriceAsc.click();
    }

    public List<String> currentItemNames() {
        wait.until(ExpectedConditions.visibilityOfAllElements(listItemNames));
        return listItemNames.stream().map(WebElement::getText).collect(java.util.stream.Collectors.toList());
    }

    public List<String> currentItemPrices() {
        wait.until(ExpectedConditions.visibilityOfAllElements(listItemPrices));
        return listItemPrices.stream().map(WebElement::getText).collect(java.util.stream.Collectors.toList());
    }
}