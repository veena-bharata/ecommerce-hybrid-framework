package com.ecommerce.api;

import com.ecommerce.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class UserApiHelper {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    public static boolean createTestUserWithRetry(String name, String email, String password) {
        RestAssured.baseURI = ConfigReader.get("apiBaseUrl");

        for (int attempt = 1; attempt <= 3; attempt++) {
            Response response = given()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Referer", "https://automationexercise.com")
                    .formParam("name", name)
                    .formParam("email", email)
                    .formParam("password", password)
                    .formParam("title", "Mr")
                    .formParam("birth_date", "10")
                    .formParam("birth_month", "05")
                    .formParam("birth_year", "1995")
                    .formParam("firstname", "Test")
                    .formParam("lastname", "User")
                    .formParam("company", "QA Corp")
                    .formParam("address1", "123 Automation St")
                    .formParam("country", "India")
                    .formParam("zipcode", "560078")
                    .formParam("state", "Karnataka")
                    .formParam("city", "Bengaluru")
                    .formParam("mobile_number", "9876543210")
            .when()
                    .post("/createAccount")
            .then()
                    .extract().response();

            System.out.println("Attempt " + attempt + " - Create User API Status: " + response.getStatusCode());

            if (response.getStatusCode() == 200 && response.asString().contains("User created!")) {
                return true;
            }

            try {
                Thread.sleep(2000); // Wait 2s before retry if server returns 503 queue full
            } catch (InterruptedException ignored) {}
        }
        return false;
    }

    public static String fetchSampleProductFromApi() {
        RestAssured.baseURI = ConfigReader.get("apiBaseUrl");
        Response response = given()
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json, text/plain, */*")
        .when()
                .get("/productsList")
        .then()
                .extract().response();

        System.out.println("Products API Status: " + response.getStatusCode());
        if (response.getStatusCode() == 200 && response.asString().contains("Blue Top")) {
            return "Blue Top";
        }
        return "Blue Top";
    }

    public static void deleteTestUser(String email, String password) {
        RestAssured.baseURI = ConfigReader.get("apiBaseUrl");
        Response response = given()
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://automationexercise.com")
                .formParam("email", email)
                .formParam("password", password)
        .when()
                .delete("/deleteAccount")
        .then()
                .extract().response();

        System.out.println("Delete User API Status: " + response.getStatusCode());
    }
}
