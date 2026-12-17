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

    private String activeEmail;
    private String activePassword;
    private String activeUserName;
    private boolean createdViaApi = false;

    @BeforeClass
    public void apiSetupUser() {
        String dynamicEmail = "qa_" + System.currentTimeMillis() + "@testmail.com";
        String dynamicPassword = "Password@123";
        String dynamicName = "AutoQAUser";

        // 1. Pre-test API verification & dynamic user setup
        UserApiHelper.fetchSampleProductFromApi();
        createdViaApi = UserApiHelper.createTestUserWithRetry(dynamicName, dynamicEmail, dynamicPassword);

        if (createdViaApi) {
            activeEmail = dynamicEmail;
            activePassword = dynamicPassword;
            activeUserName = dynamicName;
        } else {
            // Fallback to Config.properties user if demo server API is under 503 load
            System.out.println("API under 503 load; using fallback credentials from Config.properties");
            activeEmail = ConfigReader.get("fallbackEmail");
            activePassword = ConfigReader.get("fallbackPassword");
            activeUserName = ConfigReader.get("fallbackUserName");
        }
    }

    @Test(priority = 1, description = "Verify UI Login using API/Config credentials")
    public void verifyUserLoginWithApiCreatedCredentials() {
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = homePage.clickSignupLogin();
        homePage = loginPage.login(activeEmail, activePassword);

        Assert.assertTrue(homePage.getLoggedInUserText().contains(activeUserName),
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
        if (createdViaApi) {
            UserApiHelper.deleteTestUser(activeEmail, activePassword);
        }
    }
}
