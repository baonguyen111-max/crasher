package com.baosmp.baocrashv10.helpers;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * ProxyConfig — reads proxy settings from env BAO_PROXY
 * or config/baocrash-proxy.json.
 *
 * JSON format:
 *   {"type":"HTTP","host":"1.2.3.4","port":8080}
 * URL format:
 *   http://1.2.3.4:8080
 *   socks5://user:pass@1.2.3.4:1080
 */
public class ProxyConfig {

    private static volatile Proxy cached = null;
    private static volatile String cachedRaw = null;
    private static volatile boolean loaded = false;

    private static final Path CONFIG_PATH = Paths.get("config", "baocrash-proxy.json");

    public static Proxy get() {
        if (!loaded) load();
        return cached;
    }

    public static String getRaw() {
        if (!loaded) load();
        return cachedRaw;
    }

    public static void reload() {
        loaded = false;
        cached = null;
        cachedRaw = null;
    }

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;

        String raw = System.getenv("BAO_PROXY");
        if (raw == null || raw.isBlank()) {
            try {
                if (Files.isRegularFile(CONFIG_PATH)) {
                    raw = Files.readString(CONFIG_PATH).trim();
                }
            } catch (IOException e) {
                System.err.println("[ProxyConfig] read fail: " + e.getMessage());
            }
        }
        if (raw == null || raw.isBlank()) return;

        cachedRaw = raw;
        cached = parse(raw);
        if (cached == null) {
            System.err.println("[ProxyConfig] invalid proxy: " + raw);
        }
    }

    private static Proxy parse(String raw) {
        try {
            raw = raw.trim();

            if (raw.startsWith("{")) {
                String type = extractJson(raw, "type", "HTTP");
                String host = extractJson(raw, "host", "");
                String portStr = extractJson(raw, "port", "0");
                if (host.isEmpty()) return null;
                int port = Integer.parseInt(portStr);
                Proxy.Type t = "SOCKS".equalsIgnoreCase(type)
                    ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
                return new Proxy(t, new InetSocketAddress(host, port));
            }

            String s = raw;
            Proxy.Type t = Proxy.Type.HTTP;
            int schemeEnd = s.indexOf("://");
            if (schemeEnd > 0) {
                String scheme = s.substring(0, schemeEnd);
                if (scheme.toLowerCase().startsWith("socks")) t = Proxy.Type.SOCKS;
                s = s.substring(schemeEnd + 3);
            }
            int at = s.indexOf('@');
            if (at >= 0) s = s.substring(at + 1);
            int colon = s.lastIndexOf(':');
            if (colon < 0) return null;
            String host = s.substring(0, colon);
            int port = Integer.parseInt(s.substring(colon + 1));
            return new Proxy(t, new InetSocketAddress(host, port));
        } catch (Exception e) {
            System.err.println("[ProxyConfig] parse fail: " + e.getMessage());
            return null;
        }
    }

    private static String extractJson(String raw, String key, String def) {
        String needle = "\"" + key + "\"";
        int i = raw.indexOf(needle);
        if (i < 0) return def;
        int colon = raw.indexOf(':', i + needle.length());
        if (colon < 0) return def;
        int q1 = raw.indexOf('"', colon + 1);
        if (q1 >= 0) {
            int q2 = raw.indexOf('"', q1 + 1);
            if (q2 > q1) return raw.substring(q1 + 1, q2);
        }
        int start = colon + 1;
        while (start < raw.length() && Character.isWhitespace(raw.charAt(start))) start++;
        int end = start;
        while (end < raw.length() && (Character.isDigit(raw.charAt(end)) || raw.charAt(end) == '-')) end++;
        return end > start ? raw.substring(start, end) : def;
    }
}