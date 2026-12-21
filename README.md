# Автотесты cbr.ru и Wikipedia для Android

Проект проверяет через пользовательский интерфейс два приложения: сайт Банка России [cbr.ru](https://www.cbr.ru) и Android-приложение Wikipedia. Сайт тестируется на Selenium WebDriver, приложение на Appium, оба набора запускает TestNG.

На cbr.ru 7 сценариев, с учётом DataProvider 9 запусков. Тесты проверяют основные элементы главной страницы, переходят через меню в раздел Страхование и переключают сайт на английский. Поиск по сайту проверяется дважды: с фразой, которая на сайте есть, и со строкой, которой нет. Ещё один тест сверяет официальный курс доллара на выбранную дату. Даты для курсов подобраны по классам эквивалентности и граничным значениям: будний день, выходной, нижняя граница календаря курсов и день перед ней.

В приложении Wikipedia 5 сценариев. Тесты пропускают онбординг при первом запуске, ищут статью по слову, открывают её и прокручивают до раздела External links. Последний тест добавляет в настройках русский язык и находит статью в русской Википедии.

Каждый тест описывает один сценарий в форме Given / When / Then и заканчивается проверкой конкретного результата, например точного значения курса или заголовка открытой статьи. Шаги каждого сценария расписаны в разделе [Сценарии](#сценарии).

Веб- и мобильные тесты лежат в разных пакетах (`tests.web` и `tests.mobile`) и запускаются отдельно, у каждого набора свой TestNG XML и свой Maven-профиль.

Тесты написаны на Java 17 и собираются Maven. Что поставить на компьютер перед запуском, сказано в разделе [Что установить](#что-установить), как скачать проект, в разделе [Как скачать проект](#как-скачать-проект).

## Сценарии

Каждый сценарий оформлен как отдельный тест в формате Given / When / Then. Те же три шага записаны в `description` аннотации `@Test` и комментариями в теле теста.

### Веб, cbr.ru (7 сценариев, 9 запусков)

| Тест | Given | When | Then |
|---|---|---|---|
| `HomePageTest.givenHomePage_whenOpened_thenKeyElementsDisplayed` | главная страница | страница открыта | видны логотип, главное меню из 6 пунктов, кнопка поиска и переключатель EN |
| `NavigationTest.givenHomePage_whenChooseInsuranceInFinancialMarketsMenu_thenInsurancePageOpened` | главная страница | в меню Финансовые рынки выбран раздел Страхование | открыт `/insurance/` с заголовком Страхование |
| `LanguageSwitchTest.givenHomePage_whenSwitchToEnglish_thenEnglishVersionOpened` | главная на русском | нажат переключатель EN | открыт `/eng/`, в меню есть About Bank of Russia |
| `SearchTest.givenHomePage_whenSearchKeyRate_thenResultsFound` | главная страница | в поиске из шапки введено *ключевая ставка* | число найденных материалов больше 0, хотя бы один заголовок содержит искомую фразу |
| `SearchTest.givenSearchPage_whenSearchNonexistentTerm_thenNothingFoundShown` | страница поиска | введена несуществующая строка | показано сообщение Материалов не найдено, список результатов пуст |
| `CurrencyRatesTest.givenRatesPage_whenPickDate_thenRateShown` (DataProvider, 3 набора) | страница курсов валют | в календаре выбрана дата | показан официальный курс USD на эту дату |
| `CurrencyRatesTest.givenDateBeforeLowerBoundary_whenOpenRates_thenTableAbsent` | дата 30.06.1992 | открыта страница курсов на эту дату | открыта именно страница курсов, таблицы курсов на ней нет |

Даты для курсов подобраны по классам эквивалентности: будний день 03.12.2025 (77,4631), выходной 30.11.2025 (новый курс не устанавливается, действует курс на субботу 29.11, 78,2284), нижняя граница календаря 01.07.1992 (125,2600) и день перед ней. Курсы за прошедшие даты не меняются, поэтому ожидаемые значения записаны прямо в тесте.

### Android, Wikipedia (5 сценариев)

| Тест | Given | When | Then |
|---|---|---|---|
| `ExploreTest.givenFreshLaunch_whenSkipOnboarding_thenExploreScreenDisplayed` | первый запуск | онбординг пропущен | открыт экран Explore с логотипом, строкой поиска и вкладками Explore, Saved, Search, Activity, More |
| `SearchArticleTest.givenSearchScreen_whenTypeKeyword_thenResultsContainKeyword` | экран поиска | введено *Selenium* | в выдаче есть Selenium (software), все заголовки содержат слово запроса |
| `ArticleTest.givenSearchResults_whenOpenArticle_thenTitleMatches` | выдача по *Selenium* | открыта статья Selenium (software) | заголовок совпадает с выбранным результатом, описание равно Testing framework for web applications |
| `ArticleTest.givenOpenedArticle_whenScrollToExternalLinks_thenSectionDisplayed` | открыта статья | статья прокручена вниз | на экране виден раздел External links |
| `LanguageTest.givenRussianAdded_whenSearchInRussian_thenRussianArticleFound` | в настройки добавлен русский язык | в поиске выбрана вкладка РУССКИЙ и введено *Луна* | первым найдена статья Луна с описанием из русской Википедии |

## Структура

```
src/test/java/ru/autotests/
├── core/            настройки и драйверы: Config, WebDriverFactory, MobileDriverFactory,
│                    скриншот при падении (ScreenshotOnFailureListener) и интерфейс
│                    DriverHolder, через который листенер получает драйвер теста
├── pages/web/       Page Object страниц cbr.ru: BasePage, HomePage, EnglishHomePage,
│                    SectionPage, SearchResultsPage, DailyRatesPage
├── pages/mobile/    Screen Object экранов Wikipedia: BaseScreen, OnboardingScreen, ExploreScreen,
│                    SearchScreen, ArticleScreen, WikipediaLanguagesScreen
├── tests/web/       веб-тесты и BaseWebTest (свежий браузер на каждый тест)
└── tests/mobile/    мобильные тесты и BaseMobileTest (новая сессия Appium на каждый тест)
src/test/resources/
├── config.properties    URL сайта, браузер, таймауты, capabilities Appium, путь к APK
├── testng-web.xml       набор веб-тестов
└── testng-mobile.xml    набор мобильных тестов
```

Локаторы и действия с элементами есть только в классах `pages`, в тестах остаются шаги сценария и проверки. Ожидания явные (`WebDriverWait`), неявное ожидание выключено, `Thread.sleep` нет. При падении теста скриншот сохраняется в `target/screenshots`, ссылка на него попадает в отчёт TestNG.

## Что установить

Для веб-тестов хватает первых трёх строк таблицы. Мобильным тестам нужно всё, что в ней есть, и ещё Android SDK, эмулятор и Appium, их установка расписана по шагам в разделе [Мобильные тесты](#мобильные-тесты).

| Что | Зачем | Где взять | Проверка |
|---|---|---|---|
| JDK 17 или новее (проверено на 21) | на Java написаны тесты, на ней работает Maven | [Eclipse Temurin](https://adoptium.net/temurin/releases/), установщик для Windows, macOS и Linux | `java -version` |
| Google Chrome или Firefox | в них идут веб-тесты | [Chrome](https://www.google.com/chrome/), [Firefox](https://www.mozilla.org/firefox/new/) | браузер открывается |
| Git | скачать проект (можно обойтись архивом ZIP) | [git-scm.com](https://git-scm.com/downloads) | `git --version` |
| Node.js 20.19+, 22.12+ или 24 (проверено на 24.16.0) | на нём работает Appium Server, только для мобильных тестов | [nodejs.org](https://nodejs.org/en/download), версия LTS | `node -v` |

Maven отдельно ставить не нужно: в проекте лежит Maven Wrapper (`mvnw` и `mvnw.cmd`), при первом запуске он сам скачает Maven 3.9.11. Остальные Java-библиотеки (Selenium, TestNG, Appium Java Client) Maven тоже скачает сам, их список в разделе [Библиотеки](#библиотеки). Драйвер браузера (chromedriver или geckodriver) скачивает WebDriverManager при первом запуске тестов.

## Как скачать проект

```bash
git clone https://github.com/soul0nsky/cbr-wikipedia-autotests.git
cd cbr-wikipedia-autotests
```

Без Git проект скачивается архивом: на странице репозитория кнопка Code, затем Download ZIP. Все команды ниже выполняются в корне проекта, то есть в папке, где лежит `pom.xml`.

## Как читать команды

Команды ниже записаны для bash и zsh (Linux, macOS). Там, где Windows требует другой записи, рядом дан вариант для PowerShell. Общие отличия для Windows два. Вместо `./mvnw` пишется `.\mvnw.cmd`. Каждый параметр `-D` в PowerShell [берётся в двойные кавычки](https://learn.microsoft.com/en-us/archive/blogs/silverlining/powershell-and-maven), например `"-Dandroid.avd="`, иначе Maven завершается ошибкой.

## Веб-тесты

Нужны только JDK и браузер из раздела [Что установить](#что-установить), больше ничего.

### Запуск

```bash
./mvnw test                                    # Chrome с окном браузера
./mvnw test -Dheadless=true                    # Chrome без окна
./mvnw test -Dbrowser=firefox -Dheadless=true  # Firefox без окна
```

```powershell
.\mvnw.cmd test "-Dbrowser=firefox" "-Dheadless=true"
```

По умолчанию запускается набор веб-тестов. То же явно задаёт профиль `web`: `./mvnw test -Pweb`. Из IDE набор запускается через `src/test/resources/testng-web.xml`. На Linux без графической оболочки (сервер, контейнер) браузер можно запустить только с `-Dheadless=true`.

## Мобильные тесты

### Что нужно

1. **JDK 17+**, как для веб-тестов. Переменная `JAVA_HOME` должна указывать на него: по ней Appium находит Java ([требования драйвера UiAutomator2](https://appium.io/docs/en/latest/quickstart/uiauto2-driver/)).

2. **Android SDK.** Проще всего поставить [Android Studio](https://developer.android.com/studio), открыть Tools > SDK Manager и [отметить пакеты](https://developer.android.com/studio/intro/update): на вкладке SDK Platforms Android 14 (API 34), на вкладке SDK Tools Android SDK Build-Tools, Android SDK Command-line Tools, Android Emulator и Android SDK Platform-Tools. Command-line Tools нужны для `avdmanager` в шаге 6, Build-Tools для Appium: из них он берёт `apksigner` для проверки APK. Путь к SDK Android Studio показывает там же, в поле Android SDK Location.

   Без Android Studio подойдут [command-line tools](https://developer.android.com/studio#command-line-tools-only). Внутри архива лежит папка `cmdline-tools`, её содержимое переносится в папку SDK по пути `cmdline-tools/latest`, так что `sdkmanager` оказывается в `cmdline-tools/latest/bin` ([инструкция](https://developer.android.com/tools/sdkmanager)). Для macOS это `~/Library/Android/sdk/cmdline-tools/latest/bin/sdkmanager`, пути для других ОС в таблице ниже. При другой раскладке `sdkmanager` не находит корень SDK.

   Обычное место SDK:

   | ОС | Путь |
   |---|---|
   | Windows | `%LOCALAPPDATA%\Android\Sdk` |
   | macOS | `~/Library/Android/sdk` |
   | Linux | `~/Android/Sdk` |

3. **Переменные окружения** `ANDROID_HOME`, `JAVA_HOME` и `PATH` задаются до первого вызова `sdkmanager` и постоянно, а не только в текущем терминале: Appium читает их при старте в своём окне. `ANDROID_HOME` указывает на корень SDK ([переменные Android SDK](https://developer.android.com/tools/variables)). В `PATH` добавляются три папки SDK: `platform-tools` (adb), `emulator` и `cmdline-tools/latest/bin` (sdkmanager и avdmanager, [путь из инструкции sdkmanager](https://developer.android.com/tools/sdkmanager)).

   На Linux и macOS строки дописываются в `~/.bashrc` (bash, обычно Linux) или `~/.zshrc` (zsh, по умолчанию в macOS), затем открывается новый терминал.
   ```bash
   export ANDROID_HOME="$HOME/Library/Android/sdk"   # Linux: "$HOME/Android/Sdk"
   export JAVA_HOME="$(/usr/libexec/java_home)"      # macOS; на Linux путь к JDK, например /usr/lib/jvm/java-21-openjdk-amd64
   export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
   ```
   `JAVA_HOME` в Windows ставит установщик Temurin: на экране Custom Setup включается пункт *Updating the JAVA_HOME environment variable*, по умолчанию он выключен ([инструкция Adoptium](https://adoptium.net/installation/windows/)). Остальные переменные пользователя записываются [методом SetEnvironmentVariable](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_environment_variables) или в окне *Переменные среды* панели управления, затем открывается новый терминал.
   ```powershell
   $sdk = "$env:LOCALAPPDATA\Android\Sdk"
   [Environment]::SetEnvironmentVariable("ANDROID_HOME", $sdk, "User")
   $path = [Environment]::GetEnvironmentVariable("Path", "User")
   [Environment]::SetEnvironmentVariable("Path", "$path;$sdk\platform-tools;$sdk\emulator;$sdk\cmdline-tools\latest\bin", "User")
   ```

4. **Пакеты SDK.** Если они уже отмечены в Android Studio, шаг пропускается. Иначе лицензии принимаются и пакеты ставятся командами `sdkmanager`, одинаковыми для всех ОС:
   ```bash
   sdkmanager --licenses
   sdkmanager "platform-tools" "emulator" "platforms;android-34" "build-tools;34.0.0" "system-images;android-34;google_apis;x86_64"
   ```
   Свежие версии `sdkmanager` предупреждают, что заменены командой `android sdk` и что `--licenses` больше не нужен. Это предупреждение, а не ошибка, команды выполняются.

   Образ `x86_64` подходит для процессоров Intel и AMD, то есть почти для любого компьютера на Windows и Linux. На Mac с Apple Silicon (M1 и новее) здесь и в шаге 6 вместо `x86_64` пишется `arm64-v8a`.

5. **Ускорение эмулятора.** Без аппаратного ускорения эмулятор работает очень медленно. В Windows для него включается компонент Windows Hypervisor Platform (WHPX), в Linux нужен KVM, в macOS используется встроенный Hypervisor.Framework и настраивать ничего не надо. Подробности на странице [Configure hardware acceleration](https://developer.android.com/studio/run/emulator-acceleration), работает ли ускорение, показывает команда `emulator -accel-check`.

6. **Эмулятор** с именем `wiki_api34` (имя задано в `config.properties`):
   ```bash
   avdmanager create avd -n wiki_api34 -k "system-images;android-34;google_apis;x86_64" -d pixel_6
   ```
   В Android Studio то же делается в Device Manager: Pixel 6, API 34, Google APIs.

7. **Node.js** 20.19+, 22.12+ или 24 (проверено на 24.16.0, версия записана в `.nvmrc`).

8. **Appium Server и драйвер UiAutomator2**:
   ```bash
   npm install -g appium@3.9.1
   appium driver install uiautomator2@8.7.3
   appium driver doctor uiautomator2   # должно быть 0 required fixes
   ```
   Если PowerShell сообщает, что выполнение сценариев отключено, `npm` и `appium` не запустятся. По умолчанию в Windows действует [политика Restricted](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_execution_policies), для текущего пользователя её меняет команда `Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser`.

9. **APK Wikipedia** версии 2.7.50559 с официального сервера Wikimedia. В репозиторий он не входит (79 МБ). Команды выполняются в корне проекта.
   ```bash
   mkdir -p apk
   curl -L -o apk/wikipedia-2.7.50559-r-2025-11-24.apk https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50559-r-2025-11-24.apk
   shasum -a 256 apk/wikipedia-2.7.50559-r-2025-11-24.apk   # на Linux: sha256sum
   ```
   ```powershell
   New-Item -ItemType Directory -Force apk
   curl.exe -L -o apk\wikipedia-2.7.50559-r-2025-11-24.apk https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50559-r-2025-11-24.apk
   Get-FileHash apk\wikipedia-2.7.50559-r-2025-11-24.apk -Algorithm SHA256
   ```
   SHA-256 должен совпасть с `c0abec2224e6082bf2940c5e4cf73be96681bce57f591f818a5af5adcbc505fc`. В PowerShell `curl` без `.exe` вызывает другую команду, а `curl.exe` [есть в Windows 10 и 11](https://curl.se/windows/microsoft.html) по умолчанию.

   Вручную APK ставить не нужно. Appium сам установит его, если приложения на устройстве нет, а перед каждым тестом очищает данные приложения. Если на устройстве стоит более новая Wikipedia, закреплённая версия не установится поверх неё, поэтому новую надо удалить: `adb uninstall org.wikipedia`.

### Запуск

В первом терминале запускается Appium Server:

```bash
appium
```

Во втором запускаются тесты:

```bash
./mvnw test -Pmobile
```

Если эмулятор `wiki_api34` не запущен, Appium поднимет его сам (на это уходит до 3 минут). Каждый тест начинается с чистого приложения (`noReset=false`), поэтому тесты не зависят друг от друга и от порядка запуска.

Если Википедия открывается только через прокси, эмулятор надо запустить заранее с [параметром](https://developer.android.com/studio/run/emulator-commandline) `-http-proxy`, иначе поиск в приложении не получит ответа. В примере прокси работает на этом же компьютере на порту 8080, адрес и порт берутся из настроек своего прокси:

```bash
emulator -avd wiki_api34 -http-proxy http://127.0.0.1:8080
```

Для реального телефона по USB на нём включается [отладка по USB](https://developer.android.com/studio/debug/dev-options), а в `config.properties` очищается `android.avd` и указывается `android.udid` из вывода `adb devices`.

## Параметры

Все параметры лежат в `src/test/resources/config.properties`. Любой из них переопределяется из командной строки через `-D`.

| Параметр | По умолчанию | Назначение |
|---|---|---|
| `browser` | `chrome` | `chrome` или `firefox` |
| `headless` | `false` | запуск браузера без окна |
| `web.baseUrl` | `https://www.cbr.ru` | адрес сайта |
| `web.timeoutSeconds` | `15` | таймаут явных ожиданий на сайте |
| `appium.url` | `http://127.0.0.1:4723` | адрес Appium Server |
| `android.avd` | `wiki_api34` | эмулятор, который Appium запустит сам; пусто, если устройство уже подключено |
| `android.udid` | пусто | конкретное устройство из `adb devices` |
| `app.path` | `apk/wikipedia-2.7.50559-r-2025-11-24.apk` | путь к APK |
| `mobile.timeoutSeconds` | `20` | таймаут явных ожиданий в приложении |

Запуск на уже подключённом устройстве без автозапуска эмулятора:

```bash
./mvnw test -Pmobile -Dandroid.avd= -Dandroid.udid=emulator-5554
```

```powershell
.\mvnw.cmd test -Pmobile "-Dandroid.avd=" "-Dandroid.udid=emulator-5554"
```

## Отчёты

После запуска отчёты TestNG лежат в `target/surefire-reports`: сводный `emailable-report.html` и подробный `index.html`. Скриншоты упавших тестов сохраняются в `target/screenshots`.

![Отчёт TestNG по веб-тестам](docs/img/web-report.png)

![Отчёт TestNG по мобильным тестам](docs/img/mobile-report.png)

## Где проверено

Все прогоны выполнены на MacBook Pro с Apple M4 Pro, macOS 15.7, JDK 21. На Windows и Linux проект не запускался, команды для них взяты из документации по ссылкам выше.

| Что | Окружение | Результат |
|---|---|---|
| Веб-тесты | Google Chrome 159 headless | 3 прогона подряд, 27 из 27 |
| Веб-тесты | Google Chrome 159 с окном | 3 прогона подряд, 27 из 27 |
| Веб-тесты | Firefox 161 headless | 3 прогона подряд, 27 из 27 |
| Мобильные тесты | эмулятор Pixel 6, Android 14 (API 34, arm64), Appium 3.9.1, UiAutomator2 8.7.3 | 3 прогона подряд, 15 из 15 |

Веб-набор в Chrome идёт около 4,5 минут, в Firefox меньше минуты. Мобильный набор идёт около полутора минут, если Appium и эмулятор уже запущены. Первый запуск дольше: Appium ставит APK и при необходимости поднимает эмулятор, на холодную загрузку он отводит до 3 минут.

## Библиотеки

Все Java-зависимости подключены через Maven (`pom.xml`):

| Библиотека | Версия | Зачем |
|---|---|---|
| Selenium Java | 4.55.0 | управление браузером |
| TestNG | 7.12.0 | запуск тестов, DataProvider, отчёты |
| WebDriverManager | 6.4.1 | скачивает chromedriver и geckodriver под установленный браузер |
| Appium Java Client | 11.1.0 | клиент Appium для Android |
| SLF4J Simple | 2.0.20 | вывод логов Selenium и WebDriverManager |

Maven Surefire закреплён на версии 3.5.6: начиная с 3.6.0 он не читает TestNG XML, а раздельный запуск наборов держится на них.
