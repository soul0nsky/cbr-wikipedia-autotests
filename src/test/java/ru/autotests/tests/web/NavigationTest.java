package ru.autotests.tests.web;

import org.testng.annotations.Test;
import ru.autotests.pages.web.HomePage;
import ru.autotests.pages.web.SectionPage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class NavigationTest extends BaseWebTest {

    @Test(description = "Given главная страница, When в меню «Финансовые рынки» выбран раздел «Страхование», "
            + "Then открыт раздел /insurance/ с заголовком «Страхование»")
    public void givenHomePage_whenChooseInsuranceInFinancialMarketsMenu_thenInsurancePageOpened() {
        // Given
        HomePage home = new HomePage(driver).open();

        // When
        SectionPage section = home.openSectionFromMenu("Финансовые рынки", "/insurance/");

        // Then
        assertTrue(section.currentUrl().endsWith("/insurance/"), "Неверный URL раздела: " + section.currentUrl());
        assertEquals(section.heading(), "Страхование", "Неверный заголовок раздела");
    }
}
