package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductsPage {
    private final WebDriver driver;

    private final By searchBox = By.id("search_product");
    private final By searchBtn = By.id("submit_search");
    private final By firstProductTitle = By.cssSelector(".productinfo p");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
    }

    public void searchProduct(String productName) {
        driver.findElement(searchBox).clear();
        driver.findElement(searchBox).sendKeys(productName);
        driver.findElement(searchBtn).click();
    }

    public String getFirstResultName() {
        return driver.findElement(firstProductTitle).getText();
    }
}
