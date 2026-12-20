package ru.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

/** Настройка «Wikipedia languages»: список языков пользователя и добавление нового. */
public final class WikipediaLanguagesScreen extends BaseScreen {

    private static final By LANGUAGES_LIST = id("wikipedia_languages_recycler");
    private static final By ADD_LANGUAGE = AppiumBy.xpath("//*[@resource-id='org.wikipedia:id/wiki_language_title' and @text='Add language']");
    private static final By NAVIGATE_UP = AppiumBy.accessibilityId("Navigate up");

    // Экран «All languages» свёрстан без resource-id, поэтому ищем по описанию кнопки и классу поля.
    private static final By LANGUAGE_SEARCH_BUTTON = AppiumBy.accessibilityId("Search");
    private static final By LANGUAGE_SEARCH_FIELD = AppiumBy.className("android.widget.EditText");

    public WikipediaLanguagesScreen(AndroidDriver driver) {
        super(driver);
        visible(LANGUAGES_LIST);
    }

    /**
     * Добавляет язык через поиск по списку всех языков. Порядок языков в этом списке может меняться,
     * поэтому язык не ищем прокруткой, а фильтруем по названию.
     *
     * @param nativeName название языка на нём самом, например «Русский»
     */
    public WikipediaLanguagesScreen addLanguage(String nativeName) {
        click(ADD_LANGUAGE);
        click(LANGUAGE_SEARCH_BUTTON);
        type(LANGUAGE_SEARCH_FIELD, nativeName);
        click(AppiumBy.xpath("//android.widget.TextView[@text='" + nativeName + "']"));
        // Если язык не добавился, тест упадёт здесь, на ожидании его строки в списке.
        visible(languageInList(nativeName));
        return this;
    }

    public SearchScreen backToSearch() {
        click(NAVIGATE_UP);
        return new SearchScreen(driver);
    }

    private static By languageInList(String nativeName) {
        return AppiumBy.xpath("//*[@resource-id='org.wikipedia:id/wiki_language_title' and @text='" + nativeName + "']");
    }
}
