package com.baosmp.baocrashv10.modules;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PacketFabricator {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static ScheduledExecutorService sched;
    private static volatile boolean running = false;

    public static boolean isRunning() { return running; }

    public static void stop() {
        running = false;
        if (sched != null) { sched.shutdownNow(); sched = null; }
    }

    public static List<ClickSlotC2SPacket> buildSequence(int[] slots, SlotActionType action, int repeat) {
        List<ClickSlotC2SPacket> out = new ArrayList<>();
        if (mc.player == null) return out;
        ScreenHandler h = mc.player.currentScreenHandler;
        for (int i = 0; i < repeat; i++) {
            for (int s : slots) {
                if (s < 0 || s >= h.slots.size()) continue;
                ItemStack st = h.getSlot(s).getStack();
                out.add(new ClickSlotC2SPacket(
                    h.syncId, h.getRevision(), s, 0, action, st, Int2ObjectMaps.emptyMap()));
            }
        }
        return out;
    }

    public static void send(int[] slots, SlotActionType action, int repeat, int delayMs) {
        if (running) stop();
        running = true;
        sched = Executors.newSingleThreadScheduledExecutor();
        long[] idx = {0};
        int total = slots.length * repeat;

        sched.scheduleWithFixedDelay(() -> {
            if (!running || mc.player == null) { stop(); return; }
            if (idx[0] >= total) { stop(); return; }
            ScreenHandler h = mc.player.currentScreenHandler;
            int slot = slots[(int) (idx[0] % slots.length)];
            if (slot >= 0 && slot < h.slots.size()) {
                ItemStack st = h.getSlot(slot).getStack();
                PacketCapture.sendBypass(new ClickSlotC2SPacket(
                    h.syncId, h.getRevision(), slot, 0, action,
                    st, Int2ObjectMaps.emptyMap()));
            }
            idx[0]++;
        }, 0, delayMs, TimeUnit.MILLISECONDS);
    }
}