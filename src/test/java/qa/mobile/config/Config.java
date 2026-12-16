package qa.mobile.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Settings from {@code src/test/resources/config.properties}. Any value can be overridden with a system property
 * of the same name: {@code mvn test -Dplatform=ios -Dios.deviceName="iPhone 16 Pro"}.
 */
public final class Config {

    private static final Properties PROPERTIES = load();

    private Config() {
    }

    public static Platform platform() {
        return Platform.from(get("platform"));
    }

    public static String appiumUrl() {
        return get("appium.url");
    }

    /** How long explicit waits wait for an element. */
    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("timeout.seconds")));
    }

    public static String androidAvd() {
        return get("android.avd");
    }

    public static String androidPlatformVersion() {
        return get("android.platformVersion");
    }

    public static Path androidApp() {
        return Path.of(get("android.app")).toAbsolutePath();
    }

    public static String iosDeviceName() {
        return get("ios.deviceName");
    }

    public static String iosPlatformVersion() {
        return get("ios.platformVersion");
    }

    public static Path iosApp() {
        return Path.of(get("ios.app")).toAbsolutePath();
    }

    public static String webUrl() {
        return get("web.url");
    }

    /** System property first, then config.properties. An empty value means "not set". */
    private static String get(String key) {
        var value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null) {
            throw new IllegalStateException("Setting '" + key + "' is missing in config.properties");
        }
        return value.trim();
    }

    private static Properties load() {
        var properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on the test classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
        return properties;
    }
}
