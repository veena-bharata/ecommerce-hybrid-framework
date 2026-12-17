package com.ecommerce.tests;

import com.ecommerce.api.UserApiHelper;
import com.ecommerce.base.BaseTest;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.LoginPage;
import com.ecommerce.pages.ProductsPage;
import com.ecommerce.utils.ConfigReader;
import com.ecommerce.utils.ExcelUtils;
import org.testng.Assert;
import org.testng.annotations.*;

public class EcommerceE2ETest extends BaseTest {

    private String dynamicEmail;
    private final String password = "Password@123";
    private final String userName = "AutoQAUser";

    @BeforeClass
    public void apiSetupUser() {
        // API pre-test data setup: creates a fresh user before UI tests run
        dynamicEmail = "qa_" + System.currentTimeMillis() + "@testmail.com";
        UserApiHelper.createTestUser(userName, dynamicEmail, password);
    }

    @Test(priority = 1, description = "Verify UI Login using credentials created via API")
    public void verifyUserLoginWithApiCreatedCredentials() {
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = homePage.clickSignupLogin();
        homePage = loginPage.login(dynamicEmail, password);

        Assert.assertTrue(homePage.getLoggedInUserText().contains(userName),
                "Logged-in username did not match!");
    }

    @DataProvider(name = "excelProductData")
    public Object[][] getProductSearchData() {
        return ExcelUtils.getTestData(ConfigReader.get("excelPath"), "SearchData");
    }

    @Test(priority = 2, dataProvider = "excelProductData", description = "Verify Product Search from Excel")
    public void verifyProductSearchFromExcel(String productName, String expectedCategory) {
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = homePage.clickProducts();
        productsPage.searchProduct(productName);

        Assert.assertEquals(productsPage.getFirstResultName(), productName,
                "Search result mismatch for category: " + expectedCategory);
    }

    @AfterClass(alwaysRun = true)
    public void apiCleanupUser() {
        // Clean up test user via API
        UserApiHelper.deleteTestUser(dynamicEmail, password);
    }
}
