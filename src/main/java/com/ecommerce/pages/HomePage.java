package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage {
    private final WebDriver driver;

    private final By signupLoginLink = By.cssSelector("a[href='/login']");
    private final By productsLink = By.cssSelector("a[href='/products']");
    private final By loggedInText = By.xpath("//a[contains(text(),'Logged in as')]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage clickSignupLogin() {
        driver.findElement(signupLoginLink).click();
        return new LoginPage(driver);
    }

    public ProductsPage clickProducts() {
        driver.findElement(productsLink).click();
        return new ProductsPage(driver);
    }

    public String getLoggedInUserText() {
        return driver.findElement(loggedInText).getText();
    }
}
