package com.baosmp.baocrashv10.modules;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DupeDbProbe {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final String ENDPOINT = "https://dupedb.net/api";
    private static final Map<Integer, String> pending = new ConcurrentHashMap<>();
    private static final Set<String> foundPlugins = ConcurrentHashMap.newKeySet();

    public static Set<String> getFound() { return foundPlugins; }

    public static void probe(String prefix, int id) {
        if (mc.player == null) return;
        pending.put(id, prefix);
        PacketHelper.send(new RequestCommandCompletionsC2SPacket(id, prefix));
    }

    public static void onSuggestions(int id, Collection<String> matches) {
        String prefix = pending.remove(id);
        if (prefix == null) return;
        for (String m : matches) {
            if (m.contains(":")) foundPlugins.add(m.substring(0, m.indexOf(':')));
            else if (!m.contains(" ")) foundPlugins.add(m);
        }
        if (prefix.isEmpty()) queryMatches();
    }

    private static void queryMatches() {
        if (foundPlugins.isEmpty()) return;
        try {
            String joined = String.join(",", foundPlugins);
            URL url = new URL(ENDPOINT + "?plugins=" + URLEncoder.encode(joined, StandardCharsets.UTF_8));
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(3000);
            c.setReadTimeout(3000);
            c.setRequestMethod("GET");
            try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                System.out.println("[DupeDbProbe] " + sb);
            }
        } catch (Exception e) {
            System.out.println("[DupeDbProbe] query failed: " + e.getMessage());
        }
    }

    public static void fullScan() {
        if (mc.player == null) return;
        String[] seeds = {
            "/", "/s", "/sh", "/se", "/h", "/r", "/t", "/w",
            "/p", "/b", "/m", "/c", "/e", "/l", "/d", "/n", "/g"
        };
        int id = 1;
        for (String s : seeds) probe(s, id++);
    }
}