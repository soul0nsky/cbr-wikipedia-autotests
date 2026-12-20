package ru.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/** «Официальные курсы валют на заданную дату» — /currency_base/daily/. */
public class DailyRatesPage extends BasePage {

    private static final String PATH = "/currency_base/daily/";
    private static final DateTimeFormatter RU_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final By HEADING = By.cssSelector("h1");
    private static final By DATE_BUTTON = By.cssSelector("#UniDbQuery_form .datepicker-filter_button");
    private static final By PICKER = By.cssSelector("#UniDbQuery_form .ui-datepicker");
    private static final By PICKER_OPENED = By.cssSelector("#UniDbQuery_form .datepicker-filter._open");
    // Появляется, когда скрипт повесил календарь на кнопку; до этого клик по кнопке ничего не открывает.
    private static final By PICKER_READY = By.cssSelector("#UniDbQuery_form .datepicker-filter_datepicker.hasDatepicker .ui-datepicker");
    private static final By YEAR_SELECT = By.cssSelector("#UniDbQuery_form select.ui-datepicker-year");
    private static final By MONTH_SELECT = By.cssSelector("#UniDbQuery_form select.ui-datepicker-month");
    private static final By RATES_TABLE = By.cssSelector("table.data");
    private static final By RATES_ROWS = By.cssSelector("table.data tr");

    public DailyRatesPage(WebDriver driver) {
        super(driver);
    }

    public DailyRatesPage open() {
        driver.get(baseUrl() + PATH);
        visible(DATE_BUTTON);
        present(PICKER_READY);
        return this;
    }

    /** Открывает страницу сразу на дату через параметр URL — тот же запрос, который отправляет форма. */
    public DailyRatesPage openForDate(LocalDate date) {
        driver.get(baseUrl() + PATH + "?UniDbQuery.Posted=True&UniDbQuery.To=" + date.format(RU_DATE));
        visible(HEADING);
        return this;
    }

    /**
     * Выбирает дату в календаре jQuery UI. Кнопки «Применить» нет: клик по дню сам отправляет
     * форму, и страница перезагружается с параметром UniDbQuery.To.
     */
    public DailyRatesPage pickDate(LocalDate date) {
        openCalendar();
        visible(PICKER);
        // Сначала год, потом месяц: смена года перерисовывает календарь и список месяцев.
        new Select(visible(YEAR_SELECT)).selectByValue(String.valueOf(date.getYear()));
        new Select(visible(MONTH_SELECT)).selectByValue(String.valueOf(date.getMonthValue() - 1));
        // В jQuery UI месяцы в data-month считаются с нуля. Фильтр по месяцу и году отсекает
        // «чужие» дни соседних месяцев, которые календарь рисует по краям сетки.
        click(By.xpath("//div[@id='UniDbQuery_form']//td[@data-handler='selectDay' and @data-month='"
                + (date.getMonthValue() - 1) + "' and @data-year='" + date.getYear() + "']/a[normalize-space()='"
                + date.getDayOfMonth() + "']"));
        waitForUrlContains("UniDbQuery.To=" + date.format(RU_DATE));
        visible(RATES_TABLE);
        return this;
    }

    /** Заголовок h1; неразрывные пробелы заменены обычными. */
    public String heading() {
        return textOf(HEADING).replace('\u00A0', ' ');
    }

    /** Клик по кнопке даты изредка не открывает календарь, поэтому кликаем, пока он не откроется. */
    private void openCalendar() {
        wait.until(d -> {
            if (!isPresentNow(PICKER_OPENED)) {
                d.findElement(DATE_BUTTON).click();
            }
            return isPresentNow(PICKER_OPENED);
        });
    }

    public LocalDate selectedDate() {
        return LocalDate.parse(textOf(DATE_BUTTON), RU_DATE);
    }

    public boolean isRatesTableDisplayed() {
        return isPresentNow(RATES_TABLE);
    }

    /** Курс по буквенному коду (USD, EUR…) в том виде, как на сайте, например «78,2284». */
    public Optional<String> rateFor(String currencyCode) {
        visible(RATES_TABLE);
        for (WebElement row : driver.findElements(RATES_ROWS)) {
            // Колонки: цифровой код, буквенный код, единиц, валюта, курс.
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 5 && cells.get(1).getText().trim().equals(currencyCode)) {
                return Optional.of(cells.get(4).getText().trim());
            }
        }
        return Optional.empty();
    }
}
