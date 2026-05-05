package id.rika.stockbit.hooks;

import id.rika.stockbit.utils.AppSession;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class ScenarioLifecycle {

    @Before("@android")
    public void initMobileSession(Scenario scenario) {
        System.out.println("\n[Android] >> " + scenario.getName());
        AppSession.mobile();
    }

    @After("@android")
    public void tearDownMobileSession(Scenario scenario) {
        System.out.println("[Android] << " + scenario.getName() + " | " + scenario.getStatus());
        AppSession.closeMobile();
    }

    @Before("@web")
    public void initBrowserSession(Scenario scenario) {
        System.out.println("\n[Web] >> " + scenario.getName());
        // Inisialisasi driver hanya jika belum ada
        AppSession.browser();
    }

    @After("@web")
    public void tearDownBrowserSession(Scenario scenario) {
        System.out.println("[Web] << " + scenario.getName() + " | " + scenario.getStatus());
        // Jangan quit driver supaya session/cookie tetap ada
        // AppSession.closeBrowser();
    }
}
