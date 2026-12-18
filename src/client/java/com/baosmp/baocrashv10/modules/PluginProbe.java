package com.baosmp.baocrashv10.modules;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PluginProbe — probes command autocomplete for plugin namespaces.
 * (Stub — full impl ở phần 2)
 */
public class PluginProbe {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final Map<Integer, String> pending = new ConcurrentHashMap<>();
    private static final Set<String> found = ConcurrentHashMap.newKeySet();

    public static Set<String> getFound() { return found; }

    public static void probe(String prefix, int id) {
        pending.put(id, prefix);
        PacketHelper.onClient(() -> {
            if (mc.player == null) return;
            PacketHelper.send(new RequestCommandCompletionsC2SPacket(id, prefix));
        });
    }

    public static void fullScan() {
        String[] seeds = { "/", "/s", "/h", "/r", "/t", "/w", "/p", "/b", "/m", "/c", "/e", "/l", "/d" };
        int id = 1;
        for (String s : seeds) probe(s, id++);
    }
}