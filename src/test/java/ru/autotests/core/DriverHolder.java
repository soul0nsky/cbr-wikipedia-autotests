package ru.autotests.core;

import org.openqa.selenium.WebDriver;

/** Тестовый класс, у которого есть активный драйвер. Нужен листенеру скриншотов. */
public interface DriverHolder {

    WebDriver getDriver();
}
