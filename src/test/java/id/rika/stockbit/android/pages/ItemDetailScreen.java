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

public class ItemDetailScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='Blue color']")
    private WebElement btnBlue;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/plusIV")
    private WebElement btnIncrease;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/noTV")
    private WebElement lblQty;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cartBt")
    private WebElement btnAddToCart;

    public ItemDetailScreen() {
        this.driver = AppSession.mobile();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void chooseBlue() {
        wait.until(ExpectedConditions.elementToBeClickable(btnBlue));
        btnBlue.click();
        System.out.println("[ItemDetail] Blue selected.");
    }

    public void adjustQtyTo(int target) {
        wait.until(ExpectedConditions.visibilityOf(lblQty));
        int current = readQty();
        while (current < target) {
            btnIncrease.click();
            current++;
        }
        System.out.println("[ItemDetail] Qty set to: " + target);
    }

    public int readQty() {
        return Integer.parseInt(lblQty.getText().trim());
    }

    public void tapAddToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddToCart));
        btnAddToCart.click();
        System.out.println("[ItemDetail] Added to cart.");
    }
}