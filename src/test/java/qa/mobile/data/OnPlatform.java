package qa.mobile.data;

import qa.mobile.config.Config;
import qa.mobile.config.Platform;

/**
 * A value that differs between the Android and the iOS app: a product name, an error text.
 * Tests use {@link #value()} and stay the same for both platforms.
 */
public record OnPlatform(String android, String ios) {

    public static OnPlatform same(String value) {
        return new OnPlatform(value, value);
    }

    public String value() {
        return Config.platform() == Platform.ANDROID ? android : ios;
    }

    @Override
    public String toString() {
        return value();
    }
}
