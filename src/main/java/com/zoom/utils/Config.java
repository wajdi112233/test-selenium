package com.zoom.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Lit config.properties ; toute valeur peut être surchargée par -Dcle=valeur. */
public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire config.properties", e);
        }
    }

    private Config() { }

    public static String get(String key) {
        String sys = System.getProperty(key);
        return (sys != null && !sys.isBlank()) ? sys.trim() : PROPS.getProperty(key, "").trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBool(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /** URL de base, toujours terminée par "/". */
    public static String baseUrl() {
        String u = get("base.url");
        return u.endsWith("/") ? u : u + "/";
    }
}
