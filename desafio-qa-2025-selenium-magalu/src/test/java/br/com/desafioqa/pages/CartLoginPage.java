package br.com.desafioqa.pages;

import org.junit.Assert;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartLoginPage extends BasePage {

    public void assertOnLoginPage() {
        wait.until(ExpectedConditions.urlContains("sacola.magazineluiza.com.br"));

        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL atual da sacola: " + currentUrl);

        Assert.assertTrue(
                "Não foi redirecionado para a tela de login/sacola. URL atual: " + currentUrl,
                currentUrl.contains("sacola.magazineluiza.com.br")
        );
    }
}
