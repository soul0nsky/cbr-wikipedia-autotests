package ru.autotests.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Properties;

/**
 * Настройки тестов из {@code src/test/resources/config.properties}.
 * Системное свойство с тем же ключом (-Dkey=value) имеет приоритет над файлом.
 */
public final class Config {

    private static final String FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private Config() {
    }

    public static String get(String key) {
        String value = getOrEmpty(key);
        if (value.isEmpty()) {
            throw new IllegalStateException("Параметр '" + key + "' не задан ни в " + FILE + ", ни через -D" + key);
        }
        return value;
    }

    /** Возвращает значение или пустую строку, если параметр не задан. Пустой -Dkey= тоже перекрывает файл. */
    public static String getOrEmpty(String key) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null) {
            return fromSystem.trim();
        }
        return PROPERTIES.getProperty(key, "").trim();
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static Duration getSeconds(String key) {
        return Duration.ofSeconds(getInt(key));
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException("Не найден " + FILE + " в classpath");
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + FILE, e);
        }
        return properties;
    }
}
