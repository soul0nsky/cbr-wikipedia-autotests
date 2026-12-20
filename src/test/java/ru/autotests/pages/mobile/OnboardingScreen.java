package ru.autotests.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

/** Онбординг при первом запуске: четыре слайда и кнопка Skip. */
public final class OnboardingScreen extends BaseScreen {

    private static final By SKIP = id("fragment_onboarding_skip_button");

    public OnboardingScreen(AndroidDriver driver) {
        super(driver);
        visible(SKIP);
    }

    public ExploreScreen skip() {
        click(SKIP);
        return new ExploreScreen(driver);
    }
}
