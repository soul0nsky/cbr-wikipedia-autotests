package ru.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Главная страница cbr.ru. Локаторы привязаны к основной шапке {@code #header > .offsetMenu}:
 * в разметке есть вторая, «липкая» копия шапки за верхним краем экрана, и клик уходил бы в неё.
 */
public class HomePage extends BasePage {

    private static final By LOGO = By.cssSelector("#header > .offsetMenu .header_logo");
    static final By MAIN_MENU_ITEMS = By.cssSelector("#header nav.header-nav a.header-nav_link");
    private static final By SEARCH_TOGGLE = By.cssSelector("#header > .offsetMenu .header_search a.header_search_btn");
    private static final By SEARCH_INPUT = By.cssSelector("form[data-search-form] input[name='text']");
    private static final By LANGUAGE_SWITCH = By.cssSelector("#header > .offsetMenu a[href*='SwitchLanguage']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(baseUrl() + "/");
        visible(LOGO);
        return this;
    }

    public boolean isLogoDisplayed() {
        return isPresentNow(LOGO);
    }

    public boolean isSearchToggleDisplayed() {
        return isPresentNow(SEARCH_TOGGLE);
    }

    public boolean isLanguageSwitchDisplayed() {
        return isPresentNow(LANGUAGE_SWITCH);
    }

    public List<String> mainMenuItems() {
        return textsOf(MAIN_MENU_ITEMS);
    }

    /**
     * Открывает пункт главного меню с выпадающим списком и выбирает в нём раздел.
     *
     * @param menuItem    видимый текст пункта меню, например «Финансовые рынки»
     * @param sectionPath путь раздела из выпадающего списка, например «/insurance/»
     */
    public SectionPage openSectionFromMenu(String menuItem, String sectionPath) {
        // По тексту ссылки CSS искать не умеет, поэтому здесь XPath.
        click(By.xpath("//header[@id='header']//nav[contains(@class,'header-nav')]"
                + "//a[contains(@class,'header-nav_link') and normalize-space()='" + menuItem + "']"));
        // Пункты выпадающего списка лежат в DOM всегда, но видимы только после клика по меню.
        click(By.cssSelector("#header nav.header-nav .header-nav_dropdown-list a[href='" + sectionPath + "']"));
        waitForUrlContains(sectionPath);
        return new SectionPage(driver);
    }

    public SearchResultsPage searchFromHeader(String query) {
        click(SEARCH_TOGGLE);
        typeAndSubmit(SEARCH_INPUT, query);
        return new SearchResultsPage(driver).waitLoaded();
    }

    public EnglishHomePage switchToEnglish() {
        click(LANGUAGE_SWITCH);
        waitForUrlContains("/eng/");
        return new EnglishHomePage(driver);
    }
}
