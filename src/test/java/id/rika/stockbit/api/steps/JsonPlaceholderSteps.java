package id.rika.stockbit.api.steps;

import id.rika.stockbit.utils.TestConfig;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class JsonPlaceholderSteps {

    private Response lastResponse;
    private final Map<String, Object> payload = new HashMap<>();

    @Given("the base URI points to the JSONPlaceholder API")
    public void baseUriIsConfigured() {
        RestAssured.baseURI = TestConfig.apiUrl();
        System.out.println("[API] Base URI: " + RestAssured.baseURI);
    }

    // ---- REQUEST BUILDERS ----

    @When("I submit a POST to {string} with:")
    public void submitPost(String endpoint, io.cucumber.datatable.DataTable table) {
        payload.clear();
        table.asMap(String.class, String.class).forEach((k, v) -> {
            try { payload.put(k, Integer.parseInt(v)); }
            catch (NumberFormatException ex) { payload.put(k, v); }
        });
        lastResponse = given().contentType(ContentType.JSON).body(payload)
                .log().all().when().post(endpoint).then().log().all().extract().response();
        System.out.println("[API] POST " + endpoint + " → " + lastResponse.statusCode());
    }

    @When("I submit a GET to {string}")
    public void submitGet(String endpoint) {
        lastResponse = given().log().all().when().get(endpoint)
                .then().log().all().extract().response();
        System.out.println("[API] GET " + endpoint + " → " + lastResponse.statusCode());
    }

    @When("I submit a DELETE to {string}")
    public void submitDelete(String endpoint) {
        lastResponse = given().log().all().when().delete(endpoint)
                .then().log().all().extract().response();
        System.out.println("[API] DELETE " + endpoint + " → " + lastResponse.statusCode());
    }

    @When("I submit a PUT to {string} with:")
    public void submitPut(String endpoint, io.cucumber.datatable.DataTable table) {
        payload.clear();
        table.asMap(String.class, String.class).forEach((k, v) -> {
            try { payload.put(k, Integer.parseInt(v)); }
            catch (NumberFormatException ex) { payload.put(k, v); }
        });
        lastResponse = given().contentType(ContentType.JSON).body(payload)
                .log().all().when().put(endpoint).then().log().all().extract().response();
        System.out.println("[API] PUT " + endpoint + " → " + lastResponse.statusCode());
    }

    // ---- ASSERTIONS: STATUS ----

    @Then("the HTTP status code should be {int}")
    public void httpStatusShouldBe(int expected) {
        Assert.assertEquals(lastResponse.statusCode(), expected,
                "HTTP status mismatch. Expected " + expected
                        + " but got " + lastResponse.statusCode());
        System.out.println("[API] Status OK: " + expected);
    }

    // ---- ASSERTIONS: BODY FIELDS ----

    @Then("the response field {string} should equal {string}")
    public void fieldEqualsString(String field, String expected) {
        String actual = lastResponse.jsonPath().getString(field);
        Assert.assertEquals(actual, expected,
                "Field '" + field + "' mismatch. Expected: '" + expected
                        + "' Got: '" + actual + "'");
        System.out.println("[API] " + field + " = " + actual + " ✓");
    }

    @Then("the response field {string} should equal {int}")
    public void fieldEqualsInt(String field, int expected) {
        int actual = lastResponse.jsonPath().getInt(field);
        Assert.assertEquals(actual, expected,
                "Field '" + field + "' mismatch. Expected: " + expected
                        + " Got: " + actual);
        System.out.println("[API] " + field + " = " + actual + " ✓");
    }

    @Then("the response field {string} should not be null")
    public void fieldShouldNotBeNull(String field) {
        Object val = lastResponse.jsonPath().get(field);
        Assert.assertNotNull(val, "Field '" + field + "' was null.");
        System.out.println("[API] " + field + " is not null: " + val);
    }

    @Then("the response body should be an empty JSON object")
    public void responseShouldBeEmptyObject() {
        String body = lastResponse.body().asString().trim();
        Assert.assertTrue(body.equals("{}") || body.isEmpty(),
                "Expected empty object '{}' but got: " + body);
        System.out.println("[API] Deletion response body verified: " + body);
    }

    // ---- ASSERTIONS: ARRAY LOOP ----

    @Then("every item in the response array should have a non-null {string} field")
    public void everyItemHasNonNullField(String field) {
        List<Object> values = lastResponse.jsonPath().getList(field);
        Assert.assertNotNull(values, "Response array was null.");
        Assert.assertFalse(values.isEmpty(), "Response array was empty.");
        for (int i = 0; i < values.size(); i++) {
            Assert.assertNotNull(values.get(i),
                    "Item at index [" + i + "] has a null '" + field + "'");
        }
        System.out.println("[API] All " + values.size() + " items have non-null '" + field + "'");
    }

    // ---- ASSERTIONS: JSON SCHEMA ----

    @Then("the response should validate against schema {string}")
    public void responseShouldMatchSchema(String schemaFile) {
        String path = "src/test/resources/schemas/" + schemaFile;
        File schema = new File(path);
        Assert.assertTrue(schema.exists(), "Schema file not found: " + path);
        lastResponse.then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchema(schema));
        System.out.println("[API] Schema validated: " + schemaFile);
    }
}
