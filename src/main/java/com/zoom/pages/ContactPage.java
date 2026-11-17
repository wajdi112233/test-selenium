package com.zoom.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import com.zoom.utils.Config;

public class ContactPage extends BasePage {

    private final By subject = By.cssSelector("select[name='id_contact']");
    private final By email = By.cssSelector("form[action*='nous-contacter'] input[name='from']");
    private final By message = By.cssSelector("form[action*='nous-contacter'] textarea[name='message']");
    private final By send = By.cssSelector("input[name='submitMessage']");
    private final By heading = By.cssSelector("h1");

    public ContactPage(WebDriver driver) {
        super(driver);
    }

    public ContactPage open() {
        driver.get(Config.baseUrl() + "nous-contacter");
        wait.until(ExpectedConditions.presenceOfElementLocated(subject));
        return this;
    }

    public String getHeading() {
        return textOf(visible(heading));
    }

    public boolean isFormDisplayed() {
        return visibleOrNull(subject) != null && visibleOrNull(email) != null
                && visibleOrNull(message) != null && visibleOrNull(send) != null;
    }

    public List<String> getSubjects() {
        List<String> out = new ArrayList<>();
        for (WebElement o : new Select(visible(subject)).getOptions()) {
            out.add(o.getText().trim());
        }
        return out;
    }

    /** Remplit le formulaire SANS l'envoyer (on évite de polluer la boîte du site). */
    public void fill(String subjectText, String mail, String text) {
        new Select(visible(subject)).selectByVisibleText(subjectText);
        WebElement e = visible(email);
        e.clear();
        e.sendKeys(mail);
        WebElement m = visible(message);
        m.clear();
        m.sendKeys(text);
    }

    public String getEmailValue() {
        return visible(email).getAttribute("value");
    }

    public String getMessageValue() {
        return visible(message).getAttribute("value");
    }

    public String getSelectedSubject() {
        return new Select(visible(subject)).getFirstSelectedOption().getText().trim();
    }
}
