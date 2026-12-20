package ru.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Любой тематический раздел сайта: интересует только заголовок h1. */
public class SectionPage extends BasePage {

    private static final By HEADING = By.cssSelector("h1");

    public SectionPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return textOf(HEADING);
    }
}
