package br.com.desafioqa.pages;

import org.openqa.selenium.By;

public class ProductPage extends BasePage {

    private final By productTitle = By.xpath("(//h1)[1]");
    private final By addToCartButton = By.xpath("(//button[contains(.,'Adicionar à sacola')] | //a[contains(.,'Adicionar à sacola')])[1]");
    private final By warrantyNoButton = By.xpath("//button[contains(.,'Agora Não')]");

    public String getProductTitle() {
        return getText(productTitle).trim();
    }

    public void addToCartHandlingWarranty() {
        click(addToCartButton);

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("/produto/seguros")) {
            click(warrantyNoButton);
        }
    }
}