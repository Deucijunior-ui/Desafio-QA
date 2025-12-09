package br.com.desafioqa.steps;

import br.com.desafioqa.config.DriverFactory;
import br.com.desafioqa.pages.CartLoginPage;
import br.com.desafioqa.pages.ProductPage;
import br.com.desafioqa.pages.SearchResultsPage;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class AddToCartSteps {

    private SearchResultsPage searchResultsPage;
    private ProductPage productPage;
    private CartLoginPage cartLoginPage;
    private String productName;

    @Before
    public void setUp() {
        searchResultsPage = new SearchResultsPage();
        productPage = new ProductPage();
        cartLoginPage = new CartLoginPage();
    }

    @After
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @Given("que estou na página inicial do Magazine Luiza")
    public void que_estou_na_pagina_inicial_do_magazine_luiza() {
        searchResultsPage.openHome();
    }

    @When("busco pelo produto {string}")
    public void busco_pelo_produto(String term) {
        searchResultsPage.search(term);
        searchResultsPage.waitForResults(term);
    }

    @When("abro o primeiro resultado da lista")
    public void abro_o_primeiro_resultado_da_lista() {
        searchResultsPage.openFirstResult("notebook");
        productName = productPage.getProductTitle();
        System.out.println("Produto selecionado: " + productName);
    }

    @When("adiciono o produto à sacola")
    public void adiciono_o_produto_a_sacola() {
        productPage.addToCartHandlingWarranty();
    }

    @Then("devo ser direcionado para a tela de login da sacola")
    public void devo_ser_direcionado_para_a_tela_de_login_da_sacola() {
        cartLoginPage.assertOnLoginPage();
    }
}