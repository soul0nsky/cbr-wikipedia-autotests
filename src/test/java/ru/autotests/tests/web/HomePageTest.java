package ru.autotests.tests.web;

import org.testng.annotations.Test;
import ru.autotests.pages.web.HomePage;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class HomePageTest extends BaseWebTest {

    private static final List<String> EXPECTED_MENU = List.of(
            "О Банке России", "Деятельность", "Финансовые рынки",
            "Сервисы", "Цифровой рубль", "Осторожно: мошенники!");

    @Test(description = "Given главная страница cbr.ru, When она открыта, "
            + "Then видны логотип, главное меню из шести пунктов, поиск и переключатель языка")
    public void givenHomePage_whenOpened_thenKeyElementsDisplayed() {
        // Given / When
        HomePage home = new HomePage(driver).open();

        // Then
        assertTrue(home.isLogoDisplayed(), "Логотип в шапке не отображается");
        assertEquals(home.mainMenuItems(), EXPECTED_MENU, "Пункты главного меню не совпадают");
        assertTrue(home.isSearchToggleDisplayed(), "Кнопка «Поиск по сайту» не отображается");
        assertTrue(home.isLanguageSwitchDisplayed(), "Переключатель языка EN не отображается");
    }
}
