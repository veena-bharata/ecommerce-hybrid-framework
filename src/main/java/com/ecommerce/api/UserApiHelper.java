package com.ecommerce.api;

import com.ecommerce.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class UserApiHelper {

    public static void createTestUser(String name, String email, String password) {
        RestAssured.baseURI = ConfigReader.get("apiBaseUrl");

        Response response = given()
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
                .statusCode(200)
                .extract().response();

        if (!response.asString().contains("User created!")) {
            throw new RuntimeException("API Pre-setup failed: " + response.asString());
        }
    }

    public static void deleteTestUser(String email, String password) {
        RestAssured.baseURI = ConfigReader.get("apiBaseUrl");

        given()
                .formParam("email", email)
                .formParam("password", password)
        .when()
                .delete("/deleteAccount")
        .then()
                .statusCode(200);
    }
}
