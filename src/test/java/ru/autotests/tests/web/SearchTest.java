package ru.autotests.tests.web;

import org.testng.annotations.Test;
import ru.autotests.pages.web.HomePage;
import ru.autotests.pages.web.SearchResultsPage;

import java.util.List;
import java.util.Locale;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class SearchTest extends BaseWebTest {

    // Строка, которая не совпадает ни с одним материалом, даже нечётко.
    private static final String NONEXISTENT_TERM = "qwertyuiopasdfghjklzxcvbnm1234567890";

    @Test(description = "Given главная страница, When в поиске из шапки введено «ключевая ставка», "
            + "Then найдены материалы и хотя бы один заголовок содержит «ключевая ставка»")
    public void givenHomePage_whenSearchKeyRate_thenResultsFound() {
        // Given
        HomePage home = new HomePage(driver).open();

        // When
        SearchResultsPage results = home.searchFromHeader("ключевая ставка");

        // Then
        assertTrue(results.currentUrl().contains("/search/"), "Не открылась страница поиска: " + results.currentUrl());
        assertTrue(results.foundCount() > 0, "Ничего не найдено: " + results.counterText());
        List<String> titles = results.resultTitles();
        assertFalse(titles.isEmpty(), "Список результатов пуст");
        assertTrue(titles.stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).contains("ключевая ставка")),
                "Ни один заголовок не содержит «ключевая ставка»: " + titles);
    }

    @Test(description = "Given страница поиска, When ищется несуществующая строка, "
            + "Then показано «Материалов не найдено» и список результатов пуст")
    public void givenSearchPage_whenSearchNonexistentTerm_thenNothingFoundShown() {
        // Given
        SearchResultsPage searchPage = new SearchResultsPage(driver).open();

        // When
        SearchResultsPage results = searchPage.search(NONEXISTENT_TERM);

        // Then
        assertTrue(results.counterText().startsWith("Материалов не найдено"),
                "Нет сообщения о пустой выдаче: " + results.counterText());
        assertEquals(results.foundCount(), 0, "Счётчик найденного не нулевой");
        assertTrue(results.resultTitles().isEmpty(), "Есть результаты: " + results.resultTitles());
    }
}
