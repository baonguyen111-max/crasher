package com.baosmp.baocrashv10.modules;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * PluginProbe — probes command autocomplete for plugin namespaces.
 * Result can be submitted to a reference endpoint.
 */
public class PluginProbe {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final String ENDPOINT = "https://dupedb.net/api";
    private static final Map<Integer, String> pending = new ConcurrentHashMap<>();
    private static final Set<String> found = ConcurrentHashMap.newKeySet();

    private static ExecutorService netExec;

    public static Set<String> getFound() { return found; }

    public static void probe(String prefix, int id) {
        pending.put(id, prefix);
        PacketHelper.onClient(() -> {
            if (mc.player == null) return;
            PacketHelper.send(new RequestCommandCompletionsC2SPacket(id, prefix));
        });
    }

    public static void onSuggestions(int id, Iterable<String> matches) {
        String prefix = pending.remove(id);
        if (prefix == null) return;
        for (String m : matches) {
            if (m == null) continue;
            if (m.contains(":")) found.add(m.substring(0, m.indexOf(':')));
            else if (!m.contains(" ")) found.add(m);
        }
        if (prefix.isEmpty()) queryMatches();
    }

    private static void queryMatches() {
        if (found.isEmpty()) return;
        if (netExec == null || netExec.isShutdown()) {
            netExec = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "BaoCrasher-PluginProbe");
                t.setDaemon(true);
                return t;
            });
        }
        netExec.submit(() -> {
            try {
                String joined = String.join(",", found);
                String urlStr = ENDPOINT + "?plugins="
                    + URLEncoder.encode(joined, StandardCharsets.UTF_8);

                java.net.Proxy proxy = com.baosmp.baocrashv10.helpers.ProxyConfig.get();
                HttpURLConnection c;
                if (proxy != null) {
                    c = (HttpURLConnection) URI.create(urlStr).toURL().openConnection(proxy);
                } else {
                    c = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
                }
                c.setConnectTimeout(5000);
                c.setReadTimeout(5000);
                c.setRequestMethod("GET");
                c.setRequestProperty("User-Agent", "BaoCrasher/10.0");

                try (BufferedReader r = new BufferedReader(
                        new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                    System.out.println("[PluginProbe] " + sb);
                }
            } catch (Exception e) {
                System.out.println("[PluginProbe] query failed: " + e.getMessage());
            }
        });
    }

    public static void fullScan() {
        String[] seeds = {
            "/", "/s", "/sh", "/se", "/h", "/r", "/t", "/w",
            "/p", "/b", "/m", "/c", "/e", "/l", "/d", "/n", "/g"
        };
        int id = 1;
        for (String s : seeds) probe(s, id++);
    }
}