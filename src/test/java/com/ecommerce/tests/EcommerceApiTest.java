package com.ecommerce.tests;

import com.ecommerce.api.ApiSpecFactory;
import com.ecommerce.utils.ConfigReader;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class EcommerceApiTest {

    @Test(priority = 1, description = "GET /productsList - Verify product catalog structure and SLA response time")
    public void verifyGetAllProductsList() {
        Response response = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
        .when()
                .get("/productsList")
        .then()
                .statusCode(200)
                .extract().response();

        // Validate SLA response time (< 5 seconds)
        Assert.assertTrue(response.getTime() < 5000,
                "API response time exceeded SLA: " + response.getTime() + "ms");

        JsonPath json = new JsonPath(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 200, "Inner JSON responseCode mismatch!");

        List<Map<String, Object>> products = json.getList("products");
        Assert.assertFalse(products.isEmpty(), "Products list should not be empty!");

        // Validate mandatory fields on the first product object
        Map<String, Object> firstProduct = products.get(0);
        Assert.assertNotNull(firstProduct.get("id"), "Product ID is missing");
        Assert.assertNotNull(firstProduct.get("name"), "Product name is missing");
        Assert.assertNotNull(firstProduct.get("price"), "Product price is missing");
        Assert.assertNotNull(firstProduct.get("category"), "Product category is missing");
    }

    @Test(priority = 2, description = "POST /productsList - Negative test verifying 405 Method Not Allowed")
    public void verifyPostToProductsListNotAllowed() {
        Response response = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
        .when()
                .post("/productsList")
        .then()
                .statusCode(200) // AutomationExercise wraps HTTP status inside JSON responseCode
                .extract().response();

        JsonPath json = new JsonPath(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 405, "Expected inner responseCode 405!");
        Assert.assertEquals(json.getString("message"), "This request method is not supported.");
    }

    @Test(priority = 3, description = "POST /searchProduct - Verify filtered search results match query")
    public void verifySearchProductApi() {
        String searchTerm = "Top";

        Response response = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
                .formParam("search_product", searchTerm)
        .when()
                .post("/searchProduct")
        .then()
                .statusCode(200)
                .extract().response();

        JsonPath json = new JsonPath(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 200);

        List<String> productNames = json.getList("products.name");
        Assert.assertFalse(productNames.isEmpty(), "No products returned for search term: " + searchTerm);

        // Verify at least one returned item matches the search keyword
        boolean hasMatchingItem = productNames.stream()
                .anyMatch(name -> name.toLowerCase().contains(searchTerm.toLowerCase()));
        Assert.assertTrue(hasMatchingItem, "Returned products did not match search term: " + productNames);
    }

    @Test(priority = 4, description = "POST /searchProduct - Negative test without required search_product parameter")
    public void verifySearchProductMissingParamReturns400() {
        Response response = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
        .when()
                .post("/searchProduct")
        .then()
                .statusCode(200)
                .extract().response();

        JsonPath json = new JsonPath(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 400);
        Assert.assertEquals(json.getString("message"),
                "Bad request, search_product parameter is missing in POST request.");
    }

    @Test(priority = 5, description = "POST /verifyLogin - Verify valid and invalid credential responses")
    public void verifyLoginApiValidAndInvalid() {
        // 1. Valid user check (using fallback credentials from Config.properties)
        Response validResponse = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
                .formParam("email", ConfigReader.get("fallbackEmail"))
                .formParam("password", ConfigReader.get("fallbackPassword"))
        .when()
                .post("/verifyLogin")
        .then()
                .statusCode(200)
                .extract().response();

        JsonPath validJson = new JsonPath(validResponse.asString());
        Assert.assertEquals(validJson.getInt("responseCode"), 200);
        Assert.assertEquals(validJson.getString("message"), "User exists!");

        // 2. Invalid user negative check
        Response invalidResponse = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
                .formParam("email", "nonexistent_qa_user@invalid.com")
                .formParam("password", "WrongPass123")
        .when()
                .post("/verifyLogin")
        .then()
                .statusCode(200)
                .extract().response();

        JsonPath invalidJson = new JsonPath(invalidResponse.asString());
        Assert.assertEquals(invalidJson.getInt("responseCode"), 404);
        Assert.assertEquals(invalidJson.getString("message"), "User not found!");
    }

    @Test(priority = 6, description = "GET /brandsList - Verify brand catalog extraction")
    public void verifyGetAllBrandsList() {
        Response response = given()
                .spec(ApiSpecFactory.getBaseRequestSpec())
        .when()
                .get("/brandsList")
        .then()
                .statusCode(200)
                .extract().response();

        JsonPath json = new JsonPath(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 200);

        List<String> brandNames = json.getList("brands.brand");
        Assert.assertTrue(brandNames.contains("Polo"), "Expected brand 'Polo' in brands list!");
    }
}
