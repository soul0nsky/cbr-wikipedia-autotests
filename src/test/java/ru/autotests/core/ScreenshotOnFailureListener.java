package ru.autotests.core;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Сохраняет скриншот в {@code target/screenshots} при падении теста и добавляет ссылку в отчёт TestNG.
 * <p>
 * Используется {@link IInvokedMethodListener}, а не ITestListener#onTestFailure: afterInvocation вызывается
 * сразу после тестового метода, до {@code @AfterMethod}, где драйвер закрывается.
 */
public class ScreenshotOnFailureListener implements IInvokedMethodListener {

    private static final Path DIR = Path.of("target", "screenshots");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || result.getStatus() != ITestResult.FAILURE) {
            return;
        }
        if (!(result.getInstance() instanceof DriverHolder holder)) {
            return;
        }
        WebDriver driver = holder.getDriver();
        if (!(driver instanceof TakesScreenshot camera)) {
            return;
        }
        try {
            Files.createDirectories(DIR);
            String name = result.getTestClass().getRealClass().getSimpleName() + "."
                    + result.getMethod().getMethodName() + "_" + LocalDateTime.now().format(TS) + ".png";
            Path file = DIR.resolve(name);
            Files.write(file, camera.getScreenshotAs(OutputType.BYTES));
            Reporter.setCurrentTestResult(result);
            Reporter.log("Скриншот: <a href='../screenshots/" + name + "'>" + name + "</a>");
        } catch (IOException | RuntimeException e) {
            // Скриншот вспомогательный: его ошибка не должна маскировать причину падения теста.
            Reporter.log("Скриншот не сохранён: " + e.getMessage());
        }
    }
}
