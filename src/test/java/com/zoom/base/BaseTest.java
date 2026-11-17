package com.zoom.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.zoom.utils.DriverFactory;

/**
 * Chaque test démarre un navigateur neuf : sessions et paniers isolés,
 * aucun test ne dépend d'un autre.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.create();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    /** Utilisé par le listener pour la capture d'écran. */
    public WebDriver getDriver() {
        return driver;
    }
}
