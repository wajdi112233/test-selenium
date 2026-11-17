package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.zoom.base.BaseTest;
import com.zoom.pages.CategoryPage;
import com.zoom.pages.HomePage;

public class CategoryTests extends BaseTest {

    @Test(description = "TC05 - Ouvrir la catégorie PC Portables")
    public void tc05_openLaptopsCategory() {
        CategoryPage page = new CategoryPage(driver).open("914-pc-portables");
        Assert.assertTrue(driver.getCurrentUrl().contains("pc-portables"), "URL de catégorie incorrecte");
        Assert.assertTrue(page.getHeading().toLowerCase().contains("pc portables"),
                "Titre de catégorie inattendu : " + page.getHeading());
        Assert.assertTrue(page.countProducts() > 0, "La catégorie ne contient aucun produit");
        Assert.assertTrue(page.getTotalProductsText().toLowerCase().contains("produit"),
                "Le compteur de produits est absent : " + page.getTotalProductsText());
    }

    @Test(description = "TC06 - Ouvrir une catégorie depuis le menu principal")
    public void tc06_openCategoryFromMenu() {
        HomePage home = new HomePage(driver).open();
        CategoryPage page = home.openCategoryFromMenu("/695-informatique");
        Assert.assertTrue(driver.getCurrentUrl().contains("695-informatique"), "Navigation non effectuée");
        Assert.assertTrue(page.getHeading().toLowerCase().contains("informatique"),
                "Titre inattendu : " + page.getHeading());
    }

    @Test(description = "TC07 - Pagination d'une catégorie (page 2)")
    public void tc07_pagination() {
        CategoryPage page = new CategoryPage(driver).open("914-pc-portables");
        Assert.assertTrue(page.hasPage(2), "Le lien vers la page 2 est absent");
        page.goToPage(2);
        Assert.assertTrue(driver.getCurrentUrl().contains("page=2"), "La page 2 n'est pas affichée");
        Assert.assertTrue(page.countProducts() > 0, "La page 2 ne contient aucun produit");
    }
}
