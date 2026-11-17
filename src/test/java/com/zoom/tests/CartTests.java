package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.zoom.base.BaseTest;
import com.zoom.pages.CartPage;
import com.zoom.pages.HomePage;
import com.zoom.pages.ProductPage;
import com.zoom.utils.Config;

public class CartTests extends BaseTest {

    /** Prépare un panier contenant 1 produit "En stock" ; retourne le titre du produit. */
    private String addOneProductToCart() {
        ProductPage product = new HomePage(driver).open()
                .search(Config.get("cart.search.term"))
                .openFirstInStockProduct();
        String title = product.getTitleText();
        product.addToCart();
        return title;
    }

    @Test(description = "TC14 - Le panier affiche le produit ajouté et le sous-total")
    public void tc14_verifyCartContent() {
        String title = addOneProductToCart();
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.countLines(), 1, "Le panier devrait contenir 1 ligne");
        Assert.assertEquals(cart.getFirstLineName(), title, "Le produit du panier ne correspond pas");
        Assert.assertTrue(cart.getSubtotalText().contains("TND"), "Le sous-total en TND est absent");
        Assert.assertTrue(cart.isCheckoutButtonDisplayed(), "Le bouton 'Commander' doit être affiché");
    }

    @Test(description = "TC15 - Supprimer le produit du panier")
    public void tc15_removeProductFromCart() {
        addOneProductToCart();
        CartPage cart = new CartPage(driver).open();
        cart.removeFirstLine();
        Assert.assertTrue(cart.isEmpty(), "Le panier devrait être vide après la suppression");
        Assert.assertEquals(cart.getCartCount(), 0, "Le compteur du panier devrait être à 0");
    }

    @Test(description = "TC16 - Un panier neuf est vide")
    public void tc16_emptyCartByDefault() {
        CartPage cart = new CartPage(driver).open();
        Assert.assertEquals(cart.countLines(), 0, "Aucune ligne ne devrait exister");
        Assert.assertEquals(cart.getCartCount(), 0, "Le compteur devrait être à 0");
    }
}
