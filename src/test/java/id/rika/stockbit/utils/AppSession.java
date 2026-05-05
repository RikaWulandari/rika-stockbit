package id.rika.stockbit.utils;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * AppSession manages the lifecycle of both mobile (Appium) and browser (Selenium) drivers.
 * Drivers are lazily initialised and held as thread-local singletons per test run.
 */
public class AppSession {

    private static AndroidDriver mobileDriver;
    private static WebDriver browserDriver;

    // -------------------------------------------------------
    //  MOBILE (Android / Appium)
    // -------------------------------------------------------

    public static AndroidDriver mobile() {
        if (mobileDriver == null) {
            UiAutomator2Options caps = new UiAutomator2Options();
            caps.setDeviceName(TestConfig.deviceName());
            caps.setPlatformName("Android");
            caps.setPlatformVersion(TestConfig.platformVersion());
            caps.setApp(new File(TestConfig.apkPath()).getAbsolutePath());
            caps.setAppPackage(TestConfig.appPackage());
            caps.setAppActivity(TestConfig.appActivity());
            caps.setAutoGrantPermissions(true);
            caps.setNoReset(false);
            caps.setNewCommandTimeout(Duration.ofSeconds(60));

            try {
                mobileDriver = new AndroidDriver(new URL(TestConfig.appiumUrl()), caps);
                mobileDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                System.out.println("[AppSession] Mobile driver ready.");
            } catch (MalformedURLException ex) {
                throw new RuntimeException("Bad Appium URL: " + TestConfig.appiumUrl(), ex);
            }
        }
        return mobileDriver;
    }

    public static void closeMobile() {
        if (mobileDriver != null) {
            mobileDriver.quit();
            mobileDriver = null;
            System.out.println("[AppSession] Mobile driver closed.");
        }
    }

    // -------------------------------------------------------
    //  BROWSER (Web / Selenium)
    // -------------------------------------------------------

    public static WebDriver browser() {
        if (browserDriver == null) {
            ChromeOptions opts = new ChromeOptions();
            opts.setExperimentalOption("debuggerAddress", "127.0.0.1:9222");
            browserDriver = new ChromeDriver(opts);
            System.out.println("[AppSession] Connected to existing Chrome session.");
        }
        return browserDriver;
    }

    public static void closeBrowser() {
        if (browserDriver != null) {
            browserDriver.quit();
            browserDriver = null;
            System.out.println("[AppSession] Browser driver closed.");
        }
    }
}
