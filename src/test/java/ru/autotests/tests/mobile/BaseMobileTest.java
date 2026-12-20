package ru.autotests.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import ru.autotests.core.DriverHolder;
import ru.autotests.core.MobileDriverFactory;
import ru.autotests.pages.mobile.OnboardingScreen;
import ru.autotests.pages.mobile.SearchScreen;

/** Общая настройка мобильных тестов: новая сессия Appium и чистое приложение на каждый тест. */
public abstract class BaseMobileTest implements DriverHolder {

    protected AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startApp() {
        driver = MobileDriverFactory.create();
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    /** Пропускает онбординг и открывает поиск с экрана Explore: с этого начинается большинство сценариев. */
    protected SearchScreen openSearchFromExplore() {
        return new OnboardingScreen(driver).skip().openSearch();
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }
}
