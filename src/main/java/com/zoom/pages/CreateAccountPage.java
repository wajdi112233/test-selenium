package com.zoom.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.zoom.utils.Config;

public class CreateAccountPage extends BasePage {

    private final By heading = By.cssSelector("h1");

    public CreateAccountPage(WebDriver driver) {
        super(driver);
    }

    public CreateAccountPage open() {
        driver.get(Config.baseUrl() + "connexion?create_account=1");
        wait.until(ExpectedConditions.presenceOfElementLocated(heading));
        return this;
    }

    public String getHeading() {
        return textOf(visible(heading));
    }

    public boolean hasField(String name) {
        return isPresent(By.cssSelector("form input[name='" + name + "']"));
    }
}
