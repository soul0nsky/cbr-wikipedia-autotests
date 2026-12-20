package ru.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.autotests.core.Config;

import java.util.List;
import java.util.Locale;

/** Экран поиска: поле ввода, переключатель языков и список результатов. */
public final class SearchScreen extends BaseScreen {

    private static final By SEARCH_FIELD = id("search_src_text");
    private static final By LANGUAGES_BUTTON = id("search_lang_button");
    private static final By RESULT_TITLES = id("page_list_item_title");
    private static final By RESULT_DESCRIPTIONS = id("page_list_item_description");

    public SearchScreen(AndroidDriver driver) {
        super(driver);
        visible(SEARCH_FIELD);
    }

    /**
     * Вводит запрос и ждёт, пока выдача обновится под него. Приложение ищет с задержкой после ввода,
     * и какое-то время на экране остаётся выдача по прошлому запросу, поэтому ждём заголовок,
     * в котором есть сам запрос.
     */
    public SearchScreen search(String query) {
        type(SEARCH_FIELD, query);
        String needle = query.toLowerCase(Locale.ROOT);
        new WebDriverWait(driver, Config.getSeconds("mobile.timeoutSeconds"))
                .withMessage("Нет результата со словом «" + query + "»")
                .until(d -> resultTitles().stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).contains(needle)));
        return this;
    }

    public List<String> resultTitles() {
        return driver.findElements(RESULT_TITLES).stream().map(WebElement::getText).toList();
    }

    public List<String> resultDescriptions() {
        return driver.findElements(RESULT_DESCRIPTIONS).stream().map(WebElement::getText).toList();
    }

    public ArticleScreen openResult(String title) {
        click(AppiumBy.xpath("//*[@resource-id='org.wikipedia:id/page_list_item_title' and @text='" + title + "']"));
        return new ArticleScreen(driver);
    }

    public WikipediaLanguagesScreen openLanguages() {
        click(LANGUAGES_BUTTON);
        return new WikipediaLanguagesScreen(driver);
    }

    /**
     * Переключает язык поиска во вкладках над результатами. Вкладки появляются, когда в настройках
     * больше одного языка.
     *
     * @param label подпись вкладки, как на экране, например «РУССКИЙ»
     */
    public SearchScreen switchLanguage(String label) {
        click(AppiumBy.xpath("//*[@resource-id='org.wikipedia:id/language_label' and @text='" + label + "']"));
        return this;
    }
}
