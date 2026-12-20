package ru.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Статья. Текст статьи рисует WebView, но его содержимое доступно через дерево доступности:
 * вложенный WebView несёт заголовок статьи в атрибуте text, у заголовков разделов resource-id
 * совпадает с якорем раздела (External_links, See_also).
 */
public final class ArticleScreen extends BaseScreen {

    private static final By TITLE = AppiumBy.xpath("//android.webkit.WebView[@text!='']");
    private static final By DESCRIPTION = AppiumBy.xpath("//*[@resource-id='pcs-edit-section-title-description']");
    // При первом открытии статьи приложение показывает рекламу «Wikipedia games» поверх статьи.
    private static final By GAMES_PROMO_CLOSE = id("closeButton");

    public ArticleScreen(AndroidDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(GAMES_PROMO_CLOSE),
                ExpectedConditions.visibilityOfElementLocated(DESCRIPTION)));
        if (isDisplayed(GAMES_PROMO_CLOSE)) {
            click(GAMES_PROMO_CLOSE);
        }
        visible(DESCRIPTION);
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public String description() {
        return textOf(DESCRIPTION);
    }

    /**
     * Прокручивает статью до заголовка раздела.
     *
     * @param anchor якорь раздела, как в URL статьи, например «External_links»
     */
    public ArticleScreen scrollToSection(String anchor) {
        swipeUpUntilVisible(section(anchor), 30);
        return this;
    }

    public boolean isSectionDisplayed(String anchor) {
        return isDisplayed(section(anchor));
    }

    private static By section(String anchor) {
        return AppiumBy.xpath("//*[@resource-id='" + anchor + "']");
    }
}
