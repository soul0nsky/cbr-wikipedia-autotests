package ru.autotests.tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import ru.autotests.core.DriverHolder;
import ru.autotests.core.WebDriverFactory;

/**
 * Общая настройка веб-тестов: свежий браузер на каждый тест.
 * Новый драйвер на метод дороже по времени, зато тесты не зависят друг от друга
 * (cookies, открытые меню, история) и их можно запускать в любом порядке.
 */
public abstract class BaseWebTest implements DriverHolder {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        driver = WebDriverFactory.create();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }
}
