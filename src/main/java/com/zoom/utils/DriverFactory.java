package com.zoom.utils;

import java.io.File;
import java.time.Duration;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Crée le WebDriver. Par défaut Selenium Manager télécharge le bon driver.
 * Pour utiliser les drivers locaux du dossier /drivers : -Ddriver.local=true
 */
public final class DriverFactory {

    private DriverFactory() { }

    public static WebDriver create() {
        String browser = Config.get("browser").toLowerCase();
        boolean headless = Config.getBool("headless");
        boolean local = Boolean.parseBoolean(System.getProperty("driver.local", "false"));
        WebDriver driver;

        switch (browser) {
            case "firefox": {
                if (local) {
                    setDriverProperty("webdriver.gecko.driver", "geckodriver");
                }
                FirefoxOptions o = new FirefoxOptions();
                o.setPageLoadStrategy(PageLoadStrategy.NORMAL);
                if (headless) {
                    o.addArguments("-headless");
                }
                driver = new FirefoxDriver(o);
                break;
            }
            case "edge": {
                if (local) {
                    setDriverProperty("webdriver.edge.driver", "msedgedriver");
                }
                EdgeOptions o = new EdgeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--disable-notifications", "--lang=fr");
                driver = new EdgeDriver(o);
                break;
            }
            case "chrome": {
                if (local) {
                    setDriverProperty("webdriver.chrome.driver", "chromedriver");
                }
                ChromeOptions o = new ChromeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--disable-notifications", "--lang=fr",
                        "--no-sandbox", "--disable-dev-shm-usage");
                driver = new ChromeDriver(o);
                break;
            }
            default:
                throw new IllegalArgumentException("Navigateur non supporté : " + browser);
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.getInt("page.load.timeout")));
        // Pas d'attente implicite : uniquement des attentes explicites (WebDriverWait).
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        // Une taille fixe garantit l'affichage "desktop" du site (éléments mobile masqués).
        driver.manage().window().setSize(new Dimension(Config.getInt("window.width"), Config.getInt("window.height")));
        return driver;
    }

    private static void setDriverProperty(String property, String baseName) {
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        File f = new File(System.getProperty("user.dir"), "drivers/" + baseName + (windows ? ".exe" : ""));
        if (f.exists()) {
            System.setProperty(property, f.getAbsolutePath());
        }
    }
}
