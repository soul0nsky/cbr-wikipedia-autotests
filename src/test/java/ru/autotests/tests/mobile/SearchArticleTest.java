package ru.autotests.tests.mobile;

import org.testng.annotations.Test;
import ru.autotests.pages.mobile.SearchScreen;

import java.util.List;
import java.util.Locale;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class SearchArticleTest extends BaseMobileTest {

    @Test(description = "Given экран поиска, When введено «Selenium», "
            + "Then в выдаче есть статья «Selenium (software)» и все заголовки содержат слово запроса")
    public void givenSearchScreen_whenTypeKeyword_thenResultsContainKeyword() {
        // Given
        SearchScreen search = openSearchFromExplore();

        // When
        search.search("Selenium");

        // Then
        List<String> titles = search.resultTitles();
        assertFalse(titles.isEmpty(), "Выдача пуста");
        assertTrue(titles.contains("Selenium (software)"), "Нет статьи «Selenium (software)»: " + titles);
        assertTrue(titles.stream().allMatch(t -> t.toLowerCase(Locale.ROOT).contains("selenium")),
                "Есть заголовки без слова запроса: " + titles);
    }
}
