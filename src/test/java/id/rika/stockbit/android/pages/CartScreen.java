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

public class CartScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cartIV")
    private WebElement iconCart;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/titleTV")
    private List<WebElement> cartItemLabels;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/noTV")
    private List<WebElement> cartItemQtys;

    public CartScreen() {
        this.driver = AppSession.mobile();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void openCart() {
        wait.until(ExpectedConditions.elementToBeClickable(iconCart));
        iconCart.click();
        System.out.println("[Cart] Opened cart.");
    }

    public boolean hasItem(String partialName) {
        wait.until(ExpectedConditions.visibilityOfAllElements(cartItemLabels));
        return cartItemLabels.stream()
                .anyMatch(e -> e.getText().toLowerCase()
                        .contains(partialName.toLowerCase()));
    }

    public int qtyAtIndex(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(cartItemQtys));
        return Integer.parseInt(cartItemQtys.get(index).getText().trim());
    }

    public boolean isCartOpen() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(cartItemLabels));
            return true;
        } catch (Exception e) { return false; }
    }
}