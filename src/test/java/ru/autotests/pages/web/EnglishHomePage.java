package ru.autotests.pages.web;

import org.openqa.selenium.WebDriver;

import java.util.List;

/** Английская версия главной /eng/. Шапка размечена иначе, чем у русской, общее у них только главное меню. */
public class EnglishHomePage extends BasePage {

    EnglishHomePage(WebDriver driver) {
        super(driver);
        allVisible(HomePage.MAIN_MENU_ITEMS);
    }

    public List<String> mainMenuItems() {
        return textsOf(HomePage.MAIN_MENU_ITEMS);
    }
}
