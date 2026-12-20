package ru.autotests.core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.Locale;

/** Создаёт локальный WebDriver для браузера из параметра {@code browser}. */
public final class WebDriverFactory {

    /**
     * EAGER: driver.get() возвращается после DOMContentLoaded и не ждёт десятки сторонних
     * скриптов и счётчиков. Нужные элементы дальше ждут явные ожидания в страницах.
     */
    private static final PageLoadStrategy PAGE_LOAD_STRATEGY = PageLoadStrategy.EAGER;

    private WebDriverFactory() {
    }

    public static WebDriver create() {
        String browser = Config.get("browser").toLowerCase(Locale.ROOT);
        boolean headless = Config.getBoolean("headless");
        int width = Config.getInt("web.windowWidth");
        int height = Config.getInt("web.windowHeight");

        WebDriver driver = switch (browser) {
            case "chrome" -> createChrome(headless, width, height);
            case "firefox" -> createFirefox(headless);
            default -> throw new IllegalArgumentException("Неизвестный браузер: " + browser + " (ожидается chrome или firefox)");
        };

        // Неявные ожидания отключены: все ожидания в тестах явные (WebDriverWait в BasePage).
        // Смешивать неявные и явные ожидания нельзя: их таймауты складываются непредсказуемо.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Config.getSeconds("web.pageLoadTimeoutSeconds"));
        // Размер окна фиксирован: при ширине меньше 1024 px cbr.ru прячет главное меню,
        // а headless-браузер по умолчанию открывается в 800x600.
        driver.manage().window().setSize(new Dimension(width, height));
        return driver;
    }

    private static WebDriver createChrome(boolean headless, int width, int height) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PAGE_LOAD_STRATEGY);
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + width + "," + height, "--lang=ru-RU");
        // Иначе запрос сетевого времени при старте Chrome обрывает загрузку скриптов страницы (ERR_CERT_VERIFIER_CHANGED).
        options.addArguments("--disable-features=NetworkTimeServiceQuerying");
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PAGE_LOAD_STRATEGY);
        if (headless) {
            options.addArguments("-headless");
        }
        options.addPreference("intl.accept_languages", "ru-RU, ru");
        return new FirefoxDriver(options);
    }
}
