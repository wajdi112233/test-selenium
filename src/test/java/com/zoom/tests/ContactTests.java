package com.zoom.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.zoom.base.BaseTest;
import com.zoom.pages.ContactPage;
import com.zoom.utils.CsvUtils;

public class ContactTests extends BaseTest {

    @Test(description = "TC20 - Formulaire de contact : affichage et saisie (sans envoi)")
    public void tc20_contactForm() {
        ContactPage contact = new ContactPage(driver).open();
        Assert.assertTrue(contact.getHeading().toLowerCase().contains("contact"),
                "Titre inattendu : " + contact.getHeading());
        Assert.assertTrue(contact.isFormDisplayed(), "Le formulaire de contact n'est pas complet");
        Assert.assertTrue(contact.getSubjects().contains("Devis"), "Sujet 'Devis' absent : " + contact.getSubjects());

        Object[] data = CsvUtils.read("testdata/contact_form.csv")[0];
        contact.fill((String) data[0], (String) data[1], (String) data[2]);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(contact.getSelectedSubject(), data[0], "Sujet non sélectionné");
        soft.assertEquals(contact.getEmailValue(), data[1], "E-mail non saisi");
        soft.assertEquals(contact.getMessageValue(), data[2], "Message non saisi");
        soft.assertAll();
    }
}
