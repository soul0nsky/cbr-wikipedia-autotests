package ru.autotests.tests.mobile;

import org.testng.annotations.Test;
import ru.autotests.pages.mobile.ExploreScreen;
import ru.autotests.pages.mobile.OnboardingScreen;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class ExploreTest extends BaseMobileTest {

    private static final List<String> EXPECTED_TABS = List.of("Explore", "Saved", "Search", "Activity", "More");

    @Test(description = "Given первый запуск приложения, When онбординг пропущен, "
            + "Then открыт экран Explore с логотипом, строкой поиска и пятью вкладками навигации")
    public void givenFreshLaunch_whenSkipOnboarding_thenExploreScreenDisplayed() {
        // Given
        OnboardingScreen onboarding = new OnboardingScreen(driver);

        // When
        ExploreScreen explore = onboarding.skip();

        // Then
        assertTrue(explore.isWordmarkDisplayed(), "Логотип Wikipedia не отображается");
        assertTrue(explore.isSearchBarDisplayed(), "Строка поиска не отображается");
        assertEquals(explore.navigationTabs(), EXPECTED_TABS, "Вкладки нижней навигации не совпадают");
    }
}
