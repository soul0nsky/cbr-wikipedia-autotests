package ru.autotests.tests.mobile;

import org.testng.annotations.Test;
import ru.autotests.pages.mobile.ArticleScreen;
import ru.autotests.pages.mobile.SearchScreen;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ArticleTest extends BaseMobileTest {

    private static final String ARTICLE = "Selenium (software)";

    @Test(description = "Given выдача по запросу «Selenium», When открыта статья «Selenium (software)», "
            + "Then заголовок совпадает с выбранным результатом, описание равно «Testing framework for web applications»")
    public void givenSearchResults_whenOpenArticle_thenTitleMatches() {
        // Given
        SearchScreen search = openSearchFromExplore().search("Selenium");

        // When
        ArticleScreen article = search.openResult(ARTICLE);

        // Then
        assertEquals(article.title(), ARTICLE, "Открыта не та статья");
        assertEquals(article.description(), "Testing framework for web applications", "Неверное описание статьи");
    }

    @Test(description = "Given открыта статья «Selenium (software)», When статья прокручена до раздела «External links», "
            + "Then заголовок раздела отображается на экране")
    public void givenOpenedArticle_whenScrollToExternalLinks_thenSectionDisplayed() {
        // Given
        ArticleScreen article = openSearchFromExplore().search("Selenium").openResult(ARTICLE);
        assertFalse(article.isSectionDisplayed("External_links"), "Раздел виден ещё до прокрутки");

        // When
        article.scrollToSection("External_links");

        // Then
        assertTrue(article.isSectionDisplayed("External_links"), "Раздел «External links» не отображается");
    }
}
