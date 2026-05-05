package id.rika.stockbit.android.steps;

import id.rika.stockbit.android.pages.*;
import id.rika.stockbit.utils.TestConfig;
import io.cucumber.java.en.*;
import org.testng.Assert;

import java.util.List;

public class MobileSteps {

    private final LoginScreen loginScreen       = new LoginScreen();
    private final CatalogScreen catalogScreen   = new CatalogScreen();
    private final ItemDetailScreen itemDetail   = new ItemDetailScreen();
    private final CartScreen cartScreen         = new CartScreen();

    // ---- LOGIN ----

    @Given("the SauceDemo app is open on the login screen")
    public void appIsOpenOnLoginScreen() {
        System.out.println("[Step] App launched — login screen ready.");
    }

    @When("the user logs in with registered credentials")
    public void userLogsInWithRegisteredCredentials() {
        loginScreen.doLogin(TestConfig.androidUser(), TestConfig.androidPass());
    }

    @When("the user logs in with username {string} and password {string}")
    public void userLogsInWithCustomCreds(String user, String pass) {
        loginScreen.doLogin(user, pass);
    }

    @Then("the product catalog should be displayed")
    public void productCatalogShouldBeDisplayed() {
        Assert.assertTrue(catalogScreen.isVisible(),
                "Expected catalog screen after login, but it was not visible.");
        System.out.println("[Step] Catalog screen confirmed.");
    }

    // ---- PURCHASE ----

    @When("the user opens the item {string}")
    public void userOpensItem(String itemName) {
        catalogScreen.openItem(itemName);
    }

    @When("the user selects the Blue colour variant")
    public void userSelectsBlueColour() {
        itemDetail.chooseBlue();
    }

    @When("the user sets the quantity to {int}")
    public void userSetsQuantityTo(int qty) {
        itemDetail.adjustQtyTo(qty);
    }

    @When("the user taps Add to Cart")
    public void userTapsAddToCart() {
        itemDetail.tapAddToCart();
        try { Thread.sleep(2000); } catch (Exception e) {}
    }

    @When("the user navigates to the cart")
    public void userNavigatesToCart() {
        cartScreen.openCart();
    }

    @Then("the cart should include {string}")
    public void cartShouldInclude(String itemName) {
        Assert.assertTrue(cartScreen.isCartOpen(), "Cart screen did not open.");
        Assert.assertTrue(cartScreen.hasItem(itemName),
                "Item '" + itemName + "' was not found in the cart.");
        System.out.println("[Step] Cart contains: " + itemName);
    }

    @Then("the first cart item quantity should equal {int}")
    public void firstItemQtyShouldEqual(int expected) {
        int actual = cartScreen.qtyAtIndex(0);
        Assert.assertEquals(actual, expected,
                "Quantity mismatch — expected " + expected + " but got " + actual);
        System.out.println("[Step] Quantity verified: " + actual);
    }

    // ---- SORT ----

    @When("the user sorts the catalog by Name descending")
    public void userSortsByNameDesc() {
        catalogScreen.applySortNameDescending();
    }

    @When("the user sorts the catalog by Price ascending")
    public void userSortsByPriceAsc() {
        catalogScreen.applySortPriceAscending();
    }

    @Then("the catalog items should appear in reverse alphabetical order")
    public void catalogShouldBeReverseAlpha() {
        List<String> names = catalogScreen.currentItemNames();
        for (int i = 0; i < names.size() - 1; i++) {
            Assert.assertTrue(
                    names.get(i).compareToIgnoreCase(names.get(i + 1)) >= 0,
                    "Sort Z→A broken at [" + i + "]: '" + names.get(i)
                            + "' should come before '" + names.get(i + 1) + "'"
            );
        }
        System.out.println("[Step] Sort Z→A verified: " + names);
    }

    @Then("the catalog items should appear from cheapest to most expensive")
    public void catalogShouldBePriceAsc() {
        List<String> raw = catalogScreen.currentItemPrices();
        List<Double> prices = raw.stream()
                .map(p -> Double.parseDouble(p.replace("$", "")))
                .collect(java.util.stream.Collectors.toList());
        for (int i = 0; i < prices.size() - 1; i++) {
            Assert.assertTrue(prices.get(i) <= prices.get(i + 1),
                    "Price sort broken at [" + i + "]: $" + prices.get(i)
                            + " should be <= $" + prices.get(i + 1));
        }
        System.out.println("[Step] Price sort verified: " + raw);
    }
}
