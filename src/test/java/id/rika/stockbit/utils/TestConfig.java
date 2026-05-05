package id.rika.stockbit.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Reads key-value pairs from config.properties.
 * All test configuration is centralised here — no hard-coded values in test code.
 */
public class TestConfig {

    private static final Properties props = new Properties();
    private static final String CONFIG_FILE = "src/test/resources/config.properties";

    static {
        try (FileInputStream stream = new FileInputStream(CONFIG_FILE)) {
            props.load(stream);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Cannot load config.properties — check path: " + CONFIG_FILE);
        }
    }

    public static String read(String key) {
        String val = props.getProperty(key);
        if (val == null) throw new RuntimeException("Missing config key: " + key);
        return val.trim();
    }

    public static int readInt(String key)         { return Integer.parseInt(read(key)); }
    public static boolean readBool(String key)    { return Boolean.parseBoolean(read(key)); }

    // Shortcuts
    public static String apkPath()               { return read("android.apk.path"); }
    public static String deviceName()            { return read("android.device.name"); }
    public static String platformVersion()       { return read("android.platform.version"); }
    public static String appPackage()            { return read("android.app.package"); }
    public static String appActivity()           { return read("android.app.activity"); }
    public static String appiumUrl()             { return read("appium.server.url"); }
    public static String androidUser()           { return read("android.username"); }
    public static String androidPass()           { return read("android.password"); }
    public static String webUrl()                { return read("web.base.url"); }
    public static String browser()               { return read("web.browser"); }
    public static boolean headless()             { return readBool("web.headless"); }
    public static int implicitWait()             { return readInt("web.implicit.wait"); }
    public static int explicitWait()             { return readInt("web.explicit.wait"); }
    public static String apiUrl()                { return read("api.base.url"); }
    public static String get(String key) {
        return props.getProperty(key);
    }
}
