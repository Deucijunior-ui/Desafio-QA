package br.com.desafioqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

public class SearchResultsPage extends BasePage {

    private final By searchInput = By.xpath("//input[contains(@placeholder,'Buscar') or @type='search' or contains(@aria-label,'Buscar')]");
    private final By resultsTitle = By.xpath("//*[contains(translate(., 'RESULTADOS', 'resultados'),'resultados para')]");

    public void openHome() {
        driver.get("https://www.magazineluiza.com.br/");
    }

    public void search(String term) {
        waitAndFind(searchInput).sendKeys(term + Keys.ENTER);
    }

    public void waitForResults(String term) {
        wait.until(driver -> driver.getCurrentUrl().contains("busca"));
        wait.until(driver -> driver.getPageSource().toLowerCase().contains(term.toLowerCase()));
        waitAndFind(resultsTitle);
    }

    public void openFirstResult(String term) {
        String currentWindow = driver.getWindowHandle();

        By firstResultLink = By.cssSelector("a[data-testid='product-card-container'], a[href*='/produto/']");
        click(firstResultLink);

        for (String windowHandle : driver.getWindowHandles()) {
            if (!windowHandle.equals(currentWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
    }

}