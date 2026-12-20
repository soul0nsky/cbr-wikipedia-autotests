package ru.autotests.tests.web;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.autotests.pages.web.DailyRatesPage;

import java.time.LocalDate;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/**
 * Курсы на прошедшие даты не меняются, поэтому ожидаемые значения можно зафиксировать в тесте.
 * Даты разбиты на классы эквивалентности: будний день, выходной (новый курс не устанавливается,
 * действует последний установленный) и нижняя граница диапазона календаря (01.07.1992, атрибут data-min-date).
 */
public class CurrencyRatesTest extends BaseWebTest {

    private static final String RATES_HEADING = "Официальные курсы валют на заданную дату, устанавливаемые ежедневно";

    @DataProvider(name = "fixedRates")
    public Object[][] fixedRates() {
        return new Object[][]{
                // дата, код валюты, ожидаемый курс, класс эквивалентности
                {LocalDate.of(2025, 12, 3), "USD", "77,4631", "будний день"},
                {LocalDate.of(2025, 11, 30), "USD", "78,2284", "выходной день"},
                {LocalDate.of(1992, 7, 1), "USD", "125,2600", "нижняя граница диапазона"},
        };
    }

    @Test(dataProvider = "fixedRates",
            description = "Given страница курсов валют, When в календаре выбрана прошедшая дата, "
                    + "Then в таблице показан официальный курс на эту дату")
    public void givenRatesPage_whenPickDate_thenRateShown(LocalDate date, String currency, String expectedRate,
                                                           String equivalenceClass) {
        // Given
        DailyRatesPage page = new DailyRatesPage(driver).open();

        // When
        page.pickDate(date);

        // Then
        assertEquals(page.selectedDate(), date, "Календарь показывает другую дату");
        assertEquals(page.rateFor(currency).orElse("нет строки " + currency), expectedRate,
                "Неверный курс " + currency + " на " + date + " (" + equivalenceClass + ")");
    }

    @Test(description = "Given дата на день раньше нижней границы (30.06.1992), When открыта страница курсов на эту дату, "
            + "Then открыта страница курсов, но таблица курсов не отображается")
    public void givenDateBeforeLowerBoundary_whenOpenRates_thenTableAbsent() {
        // Given
        LocalDate beforeLowerBoundary = LocalDate.of(1992, 6, 30);

        // When
        DailyRatesPage page = new DailyRatesPage(driver).openForDate(beforeLowerBoundary);

        // Then
        assertEquals(page.heading(), RATES_HEADING, "Открыта не страница курсов");
        assertFalse(page.isRatesTableDisplayed(), "Таблица курсов есть для даты до начала данных");
    }
}
