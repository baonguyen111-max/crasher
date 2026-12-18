package com.baosmp.baocrashv10.helpers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.common.BrandCustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.ChunkBatchReceivedC2SPacket;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PayloadHelper — emits vanilla payload; falls back to sign/query if needed.
 */
public class PayloadHelper {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final AtomicBoolean customOk = new AtomicBoolean(true);
    private static final AtomicInteger fallbackCount = new AtomicInteger(0);

    public static boolean isCustomAvailable() { return customOk.get(); }
    public static int getFallbackCount()      { return fallbackCount.get(); }
    public static void forceFallback()        { customOk.set(false); }
    public static void resetCustom()          { customOk.set(true); }

    public static void sendBrand(int wid, int size) {
        if (customOk.get()) {
            try {
                String brand = buildBrand(wid, size);
                PacketHelper.send(new CustomPayloadC2SPacket(new BrandCustomPayload(brand)));
                return;
            } catch (RuntimeException e) {
                triggerFallback("brand", e);
            }
        }
        signFallback(wid);
    }

    public static void sendChunkBatch(int id) {
        if (customOk.get()) {
            try {
                PacketHelper.send(new ChunkBatchReceivedC2SPacket(-1f));
                return;
            } catch (RuntimeException e) {
                triggerFallback("chunkbatch", e);
            }
        }
        completionFallback(id);
    }

    public static void sendCompletion(int id, String prefix) {
        PacketHelper.send(new RequestCommandCompletionsC2SPacket(id, prefix));
    }

    public static void sendCustomGeneric(int id, String reason) {
        if (customOk.get()) {
            try {
                String brand = "g-" + reason + "-" + id;
                PacketHelper.send(new CustomPayloadC2SPacket(new BrandCustomPayload(brand)));
                return;
            } catch (RuntimeException e) {
                triggerFallback(reason, e);
            }
        }
        completionFallback(id);
    }

    private static void triggerFallback(String reason, RuntimeException e) {
        if (customOk.compareAndSet(true, false)) {
            System.err.println("[PayloadHelper] custom payload fail (" + reason + "): " + e
                + " — chuyển sang vanilla fallback");
        }
        fallbackCount.incrementAndGet();
    }

    private static String buildBrand(int wid, int size) {
        int n = Math.min(Math.max(size, 8), 240);
        String base = "b" + wid + "x";
        if (base.length() >= n) return base.substring(0, n);
        return base + "x".repeat(n - base.length());
    }

    private static void signFallback(int wid) {
        PacketHelper.onClient(() -> {
            if (mc.player == null) return;
            BlockPos base = mc.player.getBlockPos();
            String text = "{\"text\":\"" + "f".repeat(200) + wid + "\"}";
            if (text.length() > 300) text = text.substring(0, 300);
            BlockPos pos = base.add(wid % 7, 0, (wid / 7) % 7);
            PacketHelper.send(new UpdateSignC2SPacket(pos, true, text, text, text, text));
        });
    }

    private static void completionFallback(int id) {
        String payload = "/" + "c".repeat(40 + (id % 60)) + " " + id;
        PacketHelper.send(new RequestCommandCompletionsC2SPacket(id, payload));
    }
}