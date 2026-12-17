# appium-mobile-ci

[English](README.md) · **Українська**

Кросплатформні тести інтерфейсу Sauce Labs My Demo App 2.3.0 для [Android](https://github.com/saucelabs/my-demo-app-android) та [iOS](https://github.com/saucelabs/my-demo-app-ios). Окремий набір тестів перевіряє [SauceDemo](https://www.saucedemo.com) у мобільних браузерах Chrome і Safari.

Тести нативного застосунку охоплюють каталог, вхід, кошик та оформлення замовлення. Обидві платформи використовують спільні сценарії. Класи екранів враховують відмінності в навігації, локаторах і повідомленнях про помилки.

**Java 21** · Maven · Appium 3 · Appium Java Client 11 · Selenium 4.52 · TestNG · AssertJ · Allure

## Запуск у GitHub Actions

1. Відкрий [Mobile tests](https://github.com/Longtrainz/appium-mobile-ci/actions/workflows/mobile-tests.yml) і вибери **Run workflow** для гілки `main`.
2. Вибери **Platform** і **Test suite**. За замовчуванням вибрано `android` і `smoke`. Для iOS вибери `ios (macos-26)` або інше середовище macOS з того ж списку. Варіант `both (macos-26)` запускає Android на Linux та iOS на macOS 26.
3. Запусти тести. Щоб переглянути журнал виконання, відкрий відповідне завдання. На сторінці запуску в розділі **Artifacts** завантаж `android-results` або `ios-results`.

Для звичайного запуску залиш **Demo failure** вимкненим. Увімкни його, щоб побачити по одній навмисній помилці перевірки на кожній платформі. Тест додає один товар і очікує 999 товарів у кошику. У наборі `regression` ця перевірка виконується в застосунку, у решті наборів — у браузері.

На вкладці **Summary** є посилання на останній публічний звіт Allure для кожної платформи.

| Артефакт | Вміст | Термін зберігання |
| --- | --- | --- |
| `android-results` / `ios-results` | HTML-звіт Allure з докладними помилками й доступними діагностичними даними, звіти Surefire та журнали Appium. Відео виключено. | 14 днів |
| `public-android` / `public-ios` | Відфільтровані результати у форматі JSON, доступні знімки екрана та відео для тестів зі статусом Failed або Broken. | 1 доба |
| `github-pages-<attempt>` | Готовий сайт з останнім доступним звітом для кожної платформи та публічними вкладеннями. | 1 доба |

Завантажені пакети Maven і npm кешуються окремо для кожної платформи. Для Android перед тестами також зберігається знімок стану чистого емулятора. Завдання iOS кешує завантажений застосунок і передає UDID вибраного симулятора в Appium, який запускає його під час першої сесії. Перший запуск може тривати довше через підготовку кешів. Кожен тест запускає окрему сесію Appium.

| Платформа | Середовище | Пристрій | Драйвер |
| --- | --- | --- | --- |
| Android | Ubuntu | Емулятор API 34, x86_64 | UiAutomator2 |
| iOS | macOS 26 / 15 (Apple Silicon, Intel) | Симулятор iPhone, який обирається під час запуску | XCUITest |

## Набори тестів

| [Набір TestNG](src/test/resources/suites) | Що перевіряє |
| --- | --- |
| `smoke` | Основні сценарії застосунку й мобільного сайту |
| `regression` | Тести нативного застосунку, стандартний набір Maven |
| `web` | Тести в мобільному браузері |
| `full` | Усі тести застосунку й мобільного сайту |

## Локальний запуск

Встанови JDK 21, Maven і Node.js 24. Виконуй команди з кореневої папки проєкту. Вибери розділ для своєї платформи.

```bash
npm install -g appium@3.9.0
```

### Android

Встанови Android SDK і створи віртуальний пристрій `Pixel_8` в Android Studio. Задай `JAVA_HOME` та `ANDROID_HOME`. У прикладі використано стандартний шлях до SDK у macOS.

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
appium driver install uiautomator2@8.7.3
appium driver doctor uiautomator2
./scripts/download-apps.sh android
PLATFORM=android ./scripts/start-appium.sh
```

### iOS

Потрібні macOS, Xcode і симулятор iOS. Локально за замовчуванням вибрано iPhone 16 з iOS 18.6. Переглянь доступні пристрої командою `xcrun simctl list devices available`.

```bash
appium driver install xcuitest@12.22.8
appium driver doctor xcuitest
./scripts/download-apps.sh ios
PLATFORM=ios ./scripts/start-appium.sh
```

### Maven

Залиш Appium запущеним на `127.0.0.1:4723`. В іншому терміналі виконай одну з команд для свого пристрою. Під час першого запуску на iOS збірка WebDriverAgent може тривати кілька хвилин.

```bash
mvn test -Dplatform=android -Dsuite=smoke
mvn test -Dplatform=ios -Dsuite=smoke
```

Maven зчитує параметри пристрою з [config.properties](src/test/resources/config.properties). Команда `mvn test` без аргументів запускає `regression` на iOS. Параметри з `-D` діють лише для поточного запуску.

```bash
mvn test -Dplatform=android -Dandroid.avd= -Dsuite=web
mvn test -Dplatform=ios -Dios.deviceName="iPhone 16 Pro" -Dios.platformVersion=18.6
mvn test -Dplatform=ios -Dtest=CartTest
```

Порожнє значення `-Dandroid.avd=` дає змогу використати вже запущений пристрій. [Скрипт завантаження](scripts/download-apps.sh) зберігає збірки в папці `apps/`, яку Git ігнорує.

### IntelliJ IDEA

Коли Appium запущено, натисни значок запуску біля тесту, класу або набору. У конфігурації запуску TestNG в полі **VM options** вкажи `-Dplatform=android` або `-Dplatform=ios`. Для відображення кроків `@Step` в Allure додай у це поле агент AspectJ.

```text
-javaagent:$MAVEN_REPOSITORY$/org/aspectj/aspectjweaver/1.9.27/aspectjweaver-1.9.27.jar
```

## Звіти й діагностика

Після запуску відкрий локальний звіт Allure.

```bash
npx --yes allure-commandline serve target/allure-results
```

Якщо тест завершується помилкою, фреймворк намагається додати до звіту знімок екрана, дерево елементів інтерфейсу та журнал logcat для Android. Помилки сесій шукай у `target/appium.log`, результати тестів Maven — у `target/surefire-reports/`.

## Структура проєкту

Код у [src/test/java/qa/mobile](src/test/java/qa/mobile) згруповано за призначенням.

- `config/` і `driver/` завантажують налаштування та створюють окрему сесію Appium для кожного тесту. Драйвери зберігаються в `ThreadLocal`.
- `screens/` об’єднує локатори Android та iOS через `locator(android, ios)` і використовує явні очікування під час взаємодії з інтерфейсом.
- `web/` містить класи сторінок SauceDemo. У `data/` зберігаються тестові дані та значення для кожної платформи.
- `tests/app/` і `tests/web/` описують сценарії та перевіряють результати за допомогою AssertJ.

## Відмінності між платформами в My Demo App 2.3.0

| Особливість | Android | iOS |
| --- | --- | --- |
| Навігація | Бічне меню й кошик у верхній панелі | Вкладки Catalog, Cart і More |
| Назва товару | `Sauce Labs Backpack (orange)` | `Sauce Labs Backpack - Orange` |
| Порожній пароль | Текст `Enter Password` під полем | Діалогове вікно з текстом `Password is required` |
| Заблокований обліковий запис | `alice@example.com` | Відсутній |
| Інспектування WebView | Доступне в налагоджувальній збірці | `isInspectable` вимкнено |

### Відомі обмеження

- На Android застосунок може аварійно завершити роботу під час відкриття першого товару або будь-якого товару починаючи з шостого. Видалення товару може заблокувати інтерфейс на п’ять секунд.
- На iOS ціни сортуються як текст. Екранна клавіатура може перекривати кнопку входу. Після приховування клавіатури тест чекає, доки XCTest підтвердить, що кнопка Login активна й доступна для натискання. За потреби симулятор використовує клавішу Escape на клавіатурі Mac. Якщо XCTest перевищує час очікування запуску застосунку в CI, драйвер один раз повторює створення сесії.
- На обох платформах після оформлення замовлення товари можуть залишатися в кошику. Обидві збірки не підтримують прямі посилання на екрани застосунку.
