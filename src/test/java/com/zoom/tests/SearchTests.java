package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.zoom.base.BaseTest;
import com.zoom.pages.HomePage;
import com.zoom.pages.SearchResultsPage;
import com.zoom.utils.CsvUtils;

public class SearchTests extends BaseTest {

    @DataProvider(name = "searchTerms")
    public Object[][] searchTerms() {
        return CsvUtils.read("testdata/search_terms.csv");
    }

    @Test(description = "TC08 - Rechercher un produit existant (jeu de données CSV)",
            dataProvider = "searchTerms")
    public void tc08_searchExistingProduct(String term, String minResults) {
        SearchResultsPage results = new HomePage(driver).open().search(term);
        Assert.assertTrue(driver.getCurrentUrl().contains("recherche"), "Page de recherche non atteinte");
        Assert.assertTrue(results.countProducts() >= Integer.parseInt(minResults),
                "Aucun résultat pour : " + term);
        Assert.assertTrue(results.anyTitleContains(term),
                "Aucun titre de produit ne contient '" + term + "' : " + results.getProductTitles());
    }

    @Test(description = "TC09 - Rechercher un produit inexistant : aucun résultat attendu")
    public void tc09_searchUnknownProduct() {
        String gibberish = "qwxzvjkqpzzy xkcdqq";
        SearchResultsPage results = new HomePage(driver).open().search(gibberish);
        // Comportement attendu : aucun produit, ou message "aucun produit".
        // NB : lors de l'exploration manuelle le site renvoyait des produits sans rapport
        // (recherche floue) -> anomalie ANO-01 du rapport final.
        boolean noProduct = results.countProductsOrZero() == 0 || results.showsNoResultMessage();
        Assert.assertTrue(noProduct,
                "Le site renvoie des produits pour une requête absurde : " + results.getProductTitles());
    }

    @Test(description = "TC10 - Recherche via le bouton loupe")
    public void tc10_searchWithButton() {
        SearchResultsPage results = new HomePage(driver).open().searchWithButton("clavier");
        Assert.assertTrue(driver.getCurrentUrl().contains("s=clavier"), "Le terme n'est pas dans l'URL");
        Assert.assertTrue(results.countProducts() > 0, "Aucun résultat pour 'clavier'");
    }
}
