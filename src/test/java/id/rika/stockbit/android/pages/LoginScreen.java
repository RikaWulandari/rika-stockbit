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

public class LoginScreen {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    @AndroidFindBy(accessibility = "View menu")
    private WebElement btnHamburger;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Log In']")
    private WebElement menuLogin;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/nameET")
    private WebElement fieldUsername;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/passwordET")
    private WebElement fieldPassword;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/loginBtn")
    private WebElement btnLogin;

    @AndroidFindBy(xpath = "//android.view.ViewGroup[@content-desc='test-Error message']/android.widget.TextView")
    private WebElement lblError;

    public LoginScreen() {
        this.driver = AppSession.mobile();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void navigateToLogin() {
        System.out.println("[LoginScreen] Tapping hamburger menu...");
        wait.until(ExpectedConditions.elementToBeClickable(btnHamburger));
        btnHamburger.click();

        System.out.println("[LoginScreen] Tapping Log In...");
        wait.until(ExpectedConditions.elementToBeClickable(menuLogin));
        menuLogin.click();

        System.out.println("[LoginScreen] Waiting for login form...");
        wait.until(ExpectedConditions.visibilityOf(fieldUsername));
    }

    public void fillUsername(String username) {
        fieldUsername.clear();
        fieldUsername.sendKeys(username);
    }

    public void fillPassword(String password) {
        fieldPassword.clear();
        fieldPassword.sendKeys(password);
    }

    public void submitLogin() {
        btnLogin.click();
    }

    public void doLogin(String username, String password) {
        navigateToLogin();
        fillUsername(username);
        fillPassword(password);
        submitLogin();
    }

    public boolean errorVisible() {
        try { return lblError.isDisplayed(); }
        catch (Exception e) { return false; }
    }
}