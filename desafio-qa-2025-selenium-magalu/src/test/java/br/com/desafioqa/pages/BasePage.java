package br.com.desafioqa.pages;

import br.com.desafioqa.config.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected WebElement waitAndFind(By xpath) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(xpath));
    }

    protected void click(By xpath) {
        waitAndFind(xpath).click();
    }

    protected void type(By xpath, String text) {
        WebElement element = waitAndFind(xpath);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By xpath) {
        return waitAndFind(xpath).getText();
    }
}