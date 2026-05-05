package id.rika.stockbit.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/web",
        glue = { "id.rika.stockbit.web.steps", "id.rika.stockbit.hooks" },
        tags = "@web",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/web-report.html",
                "json:target/cucumber-reports/web-report.json"
        },
        monochrome = true
)
public class BrowserTestRunner extends AbstractTestNGCucumberTests {
    @Override @DataProvider(parallel = false)
    public Object[][] scenarios() { return super.scenarios(); }
}
