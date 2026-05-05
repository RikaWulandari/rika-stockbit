package id.rika.stockbit.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/android",
        glue = { "id.rika.stockbit.android.steps", "id.rika.stockbit.hooks" },
        tags = "@android",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/android-report.html",
                "json:target/cucumber-reports/android-report.json"
        },
        monochrome = true
)
public class MobileTestRunner extends AbstractTestNGCucumberTests {
    @Override @DataProvider(parallel = false)
    public Object[][] scenarios() { return super.scenarios(); }
}
