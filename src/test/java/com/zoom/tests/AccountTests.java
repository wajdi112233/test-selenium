package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.zoom.base.BaseTest;
import com.zoom.pages.CreateAccountPage;
import com.zoom.pages.LoginPage;
import com.zoom.utils.CsvUtils;

public class AccountTests extends BaseTest {

    @Test(description = "TC17 - Ouvrir la page de connexion")
    public void tc17_openLoginPage() {
        LoginPage login = new LoginPage(driver).open();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(login.isFormDisplayed(), "Le formulaire de connexion n'est pas affiché");
        soft.assertTrue(login.hasForgotPasswordLink(), "Le lien 'Mot de passe oublié' est absent");
        soft.assertTrue(login.hasCreateAccountLink(), "Le lien de création de compte est absent");
        soft.assertAll();
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return CsvUtils.read("testdata/invalid_logins.csv");
    }

    @Test(description = "TC18 - Connexion invalide : message d'erreur attendu",
            dataProvider = "invalidLogins")
    public void tc18_invalidLogin(String email, String password) {
        LoginPage login = new LoginPage(driver).open();
        login.login(email, password);
        String error = login.waitForErrorMessage();
        Assert.assertFalse(error.isEmpty(), "Aucun message d'erreur affiché pour " + email);
        Assert.assertTrue(login.isStillOnLoginPage(), "L'utilisateur ne doit pas être connecté");
    }

    @DataProvider(name = "accountFields")
    public Object[][] accountFields() {
        return CsvUtils.read("testdata/create_account_fields.csv");
    }

    @Test(description = "TC19 - Le formulaire de création de compte contient les champs attendus")
    public void tc19_createAccountForm() {
        CreateAccountPage page = new CreateAccountPage(driver).open();
        Assert.assertTrue(page.getHeading().toLowerCase().contains("compte"),
                "Titre inattendu : " + page.getHeading());
        SoftAssert soft = new SoftAssert();
        for (Object[] row : accountFields()) {
            String field = (String) row[0];
            soft.assertTrue(page.hasField(field), "Champ manquant : " + field);
        }
        soft.assertAll();
    }
}
