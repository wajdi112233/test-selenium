package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.zoom.base.BaseTest;
import com.zoom.pages.HomePage;
import com.zoom.pages.ProductPage;
import com.zoom.utils.Config;

public class ProductTests extends BaseTest {

    @Test(description = "TC11 - Sélectionner un produit depuis les résultats de recherche")
    public void tc11_selectProduct() {
        ProductPage product = new HomePage(driver).open()
                .search(Config.get("cart.search.term"))
                .openFirstProduct();
        Assert.assertTrue(driver.getCurrentUrl().endsWith(".html"), "L'URL ne correspond pas à une fiche produit");
        Assert.assertTrue(product.isTitleDisplayed(), "Le titre du produit n'est pas visible");
        Assert.assertFalse(product.getTitleText().isBlank(), "Le titre du produit est vide");
    }

    @Test(description = "TC12 - La fiche produit affiche prix, disponibilité et bouton d'ajout")
    public void tc12_productDetails() {
        ProductPage product = new HomePage(driver).open()
                .search(Config.get("cart.search.term"))
                .openFirstInStockProduct();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(product.getPriceText().contains("TND"), "Le prix en TND est absent");
        soft.assertTrue(product.getAvailabilityText().toLowerCase().contains("en stock"),
                "La disponibilité 'En stock' est absente");
        soft.assertTrue(product.isAddToCartEnabled(), "Le bouton 'Ajouter au panier' doit être actif");
        soft.assertEquals(product.getQuantityValue(), "1", "La quantité par défaut doit être 1");
        soft.assertAll();
    }

    @Test(description = "TC13 - Ajouter un produit au panier (le compteur passe à 1)")
    public void tc13_addToCart() {
        ProductPage product = new HomePage(driver).open()
                .search(Config.get("cart.search.term"))
                .openFirstInStockProduct();
        Assert.assertEquals(product.getCartCount(), 0, "Le panier devrait être vide au départ");
        product.addToCart();
        Assert.assertEquals(product.getCartCount(), 1, "Le compteur du panier devrait afficher 1");
    }
}
