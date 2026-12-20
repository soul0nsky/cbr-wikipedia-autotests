package ru.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.autotests.core.Config;

import java.util.List;

/** Общие действия страниц: только явные ожидания, без Thread.sleep. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.getSeconds("web.timeoutSeconds"));
    }

    protected static String baseUrl() {
        return Config.get("web.baseUrl");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Элемент есть в DOM, видимость не важна (например, скрытый до клика календарь). */
    protected WebElement present(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected List<WebElement> allVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected void typeAndSubmit(By locator, String text) {
        type(locator, text);
        driver.findElement(locator).sendKeys(Keys.ENTER);
    }

    /** Тексты всех видимых элементов по порядку. */
    protected List<String> textsOf(By locator) {
        return allVisible(locator).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    protected String textOf(By locator) {
        return visible(locator).getText().trim();
    }

    /** Есть ли видимый элемент прямо сейчас, без ожидания (для проверки отсутствия). */
    protected boolean isPresentNow(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String title() {
        return driver.getTitle();
    }
}
