package ru.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.util.List;

/** Главный экран Explore: логотип, строка поиска, лента и нижняя навигация. */
public final class ExploreScreen extends BaseScreen {

    private static final By WORDMARK = id("main_toolbar_wordmark");
    private static final By SEARCH_BAR = id("search_container");
    private static final By FEED = id("feed_view");
    private static final By NAV_TABS = AppiumBy.xpath("//android.widget.FrameLayout[starts-with(@resource-id,'org.wikipedia:id/nav_tab_')]");

    public ExploreScreen(AndroidDriver driver) {
        super(driver);
        visible(FEED);
    }

    public boolean isWordmarkDisplayed() {
        return isDisplayed(WORDMARK);
    }

    public boolean isSearchBarDisplayed() {
        return isDisplayed(SEARCH_BAR);
    }

    /** Подписи вкладок нижней навигации слева направо (content-desc). */
    public List<String> navigationTabs() {
        return allVisible(NAV_TABS).stream()
                .map(tab -> tab.getAttribute("content-desc"))
                .toList();
    }

    public SearchScreen openSearch() {
        click(SEARCH_BAR);
        return new SearchScreen(driver);
    }
}
