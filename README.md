# appium-mobile-ci

**English** · [Українська](README.uk.md)

Cross-platform UI tests for Sauce Labs My Demo App 2.3.0 on [Android](https://github.com/saucelabs/my-demo-app-android) and [iOS](https://github.com/saucelabs/my-demo-app-ios). The mobile web suite runs against [SauceDemo](https://www.saucedemo.com) in Chrome and Safari.

Native tests cover the catalog, sign-in, cart and checkout. Both platforms share the same test scenarios. Screen objects handle differences in navigation, locators and validation messages.

**Java 21** · Maven · Appium 3 · Appium Java Client 11 · Selenium 4.52 · TestNG · AssertJ · Allure

## Run in GitHub Actions

1. Open [Mobile tests](https://github.com/Longtrainz/appium-mobile-ci/actions/workflows/mobile-tests.yml) and select **Run workflow** on `main`.
2. Choose **Platform** and **Test suite**. The defaults are `android` and `smoke`. For iOS, choose `ios (macos-26)` or another macOS runner from the same list. Choose `both (macos-26)` to run Android on Linux and iOS on macOS 26.
3. Start the run. Open the job to follow the logs. Download `android-results` or `ios-results` from **Artifacts** on the run summary page.

Leave **Demo failure** unchecked for a normal run. Enable it to see one intentional assertion failure per platform. The cart test expects 999 items after adding one. It runs in the native app for `regression` and in the browser for all other suites.

Open **Summary** to view the latest public Allure report for each platform.

| Artifact | Contents | Retention |
| --- | --- | --- |
| `android-results` / `ios-results` | Allure HTML report with detailed errors and available diagnostics, Surefire reports and Appium logs. Videos are excluded. | 14 days |
| `public-android` / `public-ios` | Filtered test results in JSON and available screenshots and videos for failed or broken tests. | 1 day |
| `github-pages-<attempt>` | Complete site for deployment, including the latest available report for each platform and its public attachments. | 1 day |

The workflow caches Maven and npm downloads separately for each runner platform. Android also caches a clean emulator snapshot before tests start. The iOS job caches the downloaded app and passes the selected simulator UDID to Appium, which boots it on the first session. The first run can take longer while it prepares these caches. Each test still starts its own Appium session.

| Platform | Runner | Device | Driver |
| --- | --- | --- | --- |
| Android | Ubuntu | API 34 emulator, x86_64 | UiAutomator2 |
| iOS | macOS 26 / 15 (Apple Silicon, Intel) | iPhone simulator selected at runtime | XCUITest |

## Test suites

| [TestNG suite](src/test/resources/suites) | Coverage |
| --- | --- |
| `smoke` | Key native and mobile web scenarios |
| `regression` | Native app tests, the Maven default |
| `web` | Mobile browser tests |
| `full` | Native and mobile web suites |

## Run locally

Install JDK 21, Maven and Node.js 24. Run the following commands from the project root. Choose the section for your platform.

```bash
npm install -g appium@3.9.0
```

### Android

Install the Android SDK and create a `Pixel_8` virtual device in Android Studio. Set `JAVA_HOME` and `ANDROID_HOME`. The example uses the default SDK path on macOS.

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

Use macOS with Xcode and an iOS simulator. The local defaults are iPhone 16 and iOS 18.6. Check installed devices with `xcrun simctl list devices available`.

```bash
appium driver install xcuitest@12.22.8
appium driver doctor xcuitest
./scripts/download-apps.sh ios
PLATFORM=ios ./scripts/start-appium.sh
```

### Maven

Keep Appium running on `127.0.0.1:4723`. In a second terminal, run one command for your device. The first iOS session may take several minutes to build WebDriverAgent.

```bash
mvn test -Dplatform=android -Dsuite=smoke
mvn test -Dplatform=ios -Dsuite=smoke
```

Maven reads device settings from [config.properties](src/test/resources/config.properties). Running `mvn test` without arguments selects iOS and `regression`. Override settings with `-D` for a single run.

```bash
mvn test -Dplatform=android -Dandroid.avd= -Dsuite=web
mvn test -Dplatform=ios -Dios.deviceName="iPhone 16 Pro" -Dios.platformVersion=18.6
mvn test -Dplatform=ios -Dtest=CartTest
```

An empty `-Dandroid.avd=` selects an already running device. The [download script](scripts/download-apps.sh) stores builds under `apps/`, which Git ignores.

### IntelliJ IDEA

With Appium running, use the gutter icon next to a test, class or suite. Set `-Dplatform=android` or `-Dplatform=ios` in the TestNG run configuration under **VM options**. For Allure `@Step` support, add the AspectJ agent to the same field.

```text
-javaagent:$MAVEN_REPOSITORY$/org/aspectj/aspectjweaver/1.9.27/aspectjweaver-1.9.27.jar
```

## Reports and diagnostics

Open the local Allure report after a run.

```bash
npx --yes allure-commandline serve target/allure-results
```

On failure, the test framework attempts to attach a screenshot, the UI hierarchy and Android logcat output where available. Check `target/appium.log` for session errors and `target/surefire-reports/` for Maven test results.

## Project structure

Under [src/test/java/qa/mobile](src/test/java/qa/mobile) the code is organized by responsibility.

- `config/` and `driver/` load settings and create a fresh Appium session for each test. Drivers are stored in `ThreadLocal`.
- `screens/` pairs Android and iOS locators with `locator(android, ios)` and uses explicit waits for UI interactions.
- `web/` contains page objects for SauceDemo. `data/` holds test fixtures and platform-specific values.
- `tests/app/` and `tests/web/` define scenarios and verify outcomes with AssertJ.

## Platform differences in My Demo App 2.3.0

| Feature | Android | iOS |
| --- | --- | --- |
| Navigation | Drawer and cart in the header | Catalog, Cart and More tabs |
| Product name | `Sauce Labs Backpack (orange)` | `Sauce Labs Backpack - Orange` |
| Empty password | Inline `Enter Password` | Alert with `Password is required` |
| Locked account | `alice@example.com` | No equivalent |
| WebView inspection | Enabled in the debug build | `isInspectable` disabled |

### Known limitations

- On Android, opening products at positions 1 and 6 onward can crash the app. Removing an item can block the UI for five seconds.
- On iOS, prices sort as strings. The software keyboard can cover the login button. After dismissing the keyboard, the test waits for XCTest to report that the Login button is enabled and hittable. The simulator uses the Mac keyboard for the Escape fallback. In CI, the native driver retries session creation once if XCTest times out launching the app.
- Both apps can retain cart contents after checkout. Neither build supports deep links.
