package ru.autotests.core;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

/** Создаёт сессию Appium (UiAutomator2) для Android-приложения Wikipedia. Все capabilities берутся из config.properties. */
public final class MobileDriverFactory {

    private MobileDriverFactory() {
    }

    public static AndroidDriver create() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setApp(apkPath().toString())
                .setAppPackage(Config.get("app.package"))
                .setAppActivity(Config.get("app.activity"))
                // noReset=false: перед каждой сессией данные приложения сбрасываются, и тест всегда
                // начинается с экрана онбординга. Так тесты не зависят от порядка запуска.
                .setNoReset(false)
                // Без этого первый запуск может остановиться на системном диалоге разрешений.
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Config.getSeconds("mobile.newCommandTimeoutSeconds"));

        String avd = Config.getOrEmpty("android.avd");
        if (!avd.isEmpty()) {
            // Если эмулятор с этим именем не запущен, Appium поднимет его сам.
            options.setAvd(avd).setAvdLaunchTimeout(Config.getSeconds("mobile.avdLaunchTimeoutSeconds"));
        }
        String udid = Config.getOrEmpty("android.udid");
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }
        return new AndroidDriver(appiumUrl(), options);
    }

    private static Path apkPath() {
        Path apk = Path.of(Config.get("app.path")).toAbsolutePath().normalize();
        if (!Files.isRegularFile(apk)) {
            throw new IllegalStateException("APK не найден: " + apk + ". Скачайте его по ссылке из README или задайте -Dapp.path=...");
        }
        return apk;
    }

    private static URL appiumUrl() {
        String url = Config.get("appium.url");
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Некорректный appium.url: " + url, e);
        }
    }
}
