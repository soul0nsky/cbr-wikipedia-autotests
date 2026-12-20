package ru.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Страница результатов поиска /search/. */
public class SearchResultsPage extends BasePage {

    private static final By SEARCH_FIELD = By.id("Text");
    private static final By SUBMIT = By.cssSelector("#SearchForm button[type='submit']");
    private static final By COUNTER = By.cssSelector("#content .results_counter");
    private static final By RESULT_TITLES = By.cssSelector("#content .title > a");

    private static final Pattern NUMBER = Pattern.compile("\\d[\\d\\s]*");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public SearchResultsPage open() {
        driver.get(baseUrl() + "/search/");
        visible(SEARCH_FIELD);
        return this;
    }

    public SearchResultsPage search(String query) {
        type(SEARCH_FIELD, query);
        click(SUBMIT);
        return waitLoaded();
    }

    /** Страница загружена, когда виден счётчик: он есть и при пустой, и при непустой выдаче. */
    SearchResultsPage waitLoaded() {
        visible(COUNTER);
        return this;
    }

    public String counterText() {
        return textOf(COUNTER);
    }

    /** Число из строки «4645 материалов найдено»; 0, если в строке нет числа («Материалов не найдено…»). */
    public int foundCount() {
        Matcher m = NUMBER.matcher(counterText());
        return m.find() ? Integer.parseInt(m.group().replaceAll("\\s", "")) : 0;
    }

    public List<String> resultTitles() {
        return driver.findElements(RESULT_TITLES).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .map(String::trim)
                .filter(t -> !t.isEmpty())
                .toList();
    }
}
