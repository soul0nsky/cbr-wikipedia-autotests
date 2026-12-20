package ru.autotests.tests.mobile;

import org.testng.annotations.Test;
import ru.autotests.pages.mobile.SearchScreen;
import ru.autotests.pages.mobile.WikipediaLanguagesScreen;

import static org.testng.Assert.assertEquals;

public class LanguageTest extends BaseMobileTest {

    @Test(description = "Given в настройки добавлен русский язык, When в поиске выбрана вкладка «РУССКИЙ» и введено «Луна», "
            + "Then первым найдена статья «Луна» с русским описанием из русской Википедии")
    public void givenRussianAdded_whenSearchInRussian_thenRussianArticleFound() {
        // Given
        WikipediaLanguagesScreen languages = openSearchFromExplore()
                .openLanguages()
                .addLanguage("Русский");
        SearchScreen search = languages.backToSearch();

        // When
        search.switchLanguage("РУССКИЙ").search("Луна");

        // Then
        assertEquals(search.resultTitles().get(0), "Луна", "Первый результат не статья «Луна»");
        assertEquals(search.resultDescriptions().get(0), "естественный спутник Земли", "Описание не из русской Википедии");
    }
}
