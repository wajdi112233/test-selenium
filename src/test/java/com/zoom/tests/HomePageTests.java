package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.zoom.base.BaseTest;
import com.zoom.pages.HomePage;
import com.zoom.utils.CsvUtils;

public class HomePageTests extends BaseTest {

    @Test(description = "TC01 - Ouvrir la page d'accueil")
    public void tc01_openHomepage() {
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.getCurrentUrl().startsWith("https://zoom.com.tn"),
                "URL inattendue : " + home.getCurrentUrl());
        Assert.assertFalse(home.getTitle().isBlank(), "Le titre de la page est vide");
        Assert.assertTrue(home.getTitle().toLowerCase().contains("zoom"),
                "Le titre devrait mentionner 'zoom' : " + home.getTitle());
    }

    @Test(description = "TC02 - Éléments d'en-tête (logo, recherche, connexion, panier)")
    public void tc02_headerElements() {
        HomePage home = new HomePage(driver).open();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(home.isLogoLinkingToHome(), "Le logo doit pointer vers l'accueil");
        soft.assertTrue(home.isSearchBarDisplayed(), "La barre de recherche doit être affichée");
        soft.assertTrue(home.hasLoginLink(), "Le lien Connexion doit exister");
        soft.assertTrue(home.hasCartLink(), "Le lien Panier doit exister");
        soft.assertEquals(home.getCartCount(), 0, "Le panier doit être vide au premier accès");
        soft.assertAll();
    }

    @DataProvider(name = "categories")
    public Object[][] categories() {
        return CsvUtils.read("testdata/categories.csv");
    }

    @Test(description = "TC03 - Le menu principal contient les catégories attendues",
            dataProvider = "categories")
    public void tc03_menuCategories(String name, String urlFragment) {
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.menuHasCategory(urlFragment),
                "Catégorie absente du menu : " + name + " (" + urlFragment + ")");
    }

    @Test(description = "TC04 - La page d'accueil affiche des produits et un pied de page informatif")
    public void tc04_homepageProducts() {
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.countProductCards() > 0, "Aucun produit affiché sur l'accueil");
        Assert.assertTrue(home.countFooterInfoLinks() >= 3,
                "Le pied de page devrait contenir au moins 3 liens d'information (CGV, livraison...)");
    }
}
