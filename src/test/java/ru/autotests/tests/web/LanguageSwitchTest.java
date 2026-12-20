package ru.autotests.tests.web;

import org.testng.annotations.Test;
import ru.autotests.pages.web.EnglishHomePage;
import ru.autotests.pages.web.HomePage;

import static org.testng.Assert.assertTrue;

public class LanguageSwitchTest extends BaseWebTest {

    @Test(description = "Given главная страница на русском, When нажат переключатель EN, "
            + "Then открыта английская версия /eng/ с меню на английском")
    public void givenHomePage_whenSwitchToEnglish_thenEnglishVersionOpened() {
        // Given
        HomePage home = new HomePage(driver).open();

        // When
        EnglishHomePage englishHome = home.switchToEnglish();

        // Then
        assertTrue(englishHome.currentUrl().contains("/eng/"), "URL не английской версии: " + englishHome.currentUrl());
        assertTrue(englishHome.mainMenuItems().contains("About Bank of Russia"),
                "В меню нет пункта «About Bank of Russia»: " + englishHome.mainMenuItems());
        assertTrue(englishHome.title().contains("Bank of Russia"), "Заголовок вкладки не английский: " + englishHome.title());
    }
}
