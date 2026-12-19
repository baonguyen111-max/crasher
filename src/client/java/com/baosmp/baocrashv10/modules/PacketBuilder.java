package com.baosmp.baocrashv10.modules;

import com.baosmp.baocrashv10.helpers.PacketHelper;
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
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * PacketBuilder — emits ClickSlot sequences with refresh per step.
 */
public class PacketBuilder {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final AtomicBoolean running = new AtomicBoolean(false);
    private static volatile ScheduledExecutorService sched;

    public static boolean isRunning() { return running.get(); }

    public static void stop() {
        running.set(false);
        ScheduledExecutorService s = sched;
        sched = null;
        if (s != null) s.shutdownNow();
    }

    public static List<ClickSlotC2SPacket> buildSequence(int[] slots, SlotActionType action, int repeat) {
        List<ClickSlotC2SPacket> out = new ArrayList<>();
        if (mc.player == null) return out;
        ScreenHandler h = mc.player.currentScreenHandler;
        if (h == null) return out;
        for (int i = 0; i < repeat; i++) {
            for (int s : slots) {
                if (s < 0 || s >= h.slots.size()) continue;
                ItemStack st = h.getSlot(s).getStack();
                out.add(new ClickSlotC2SPacket(
                    h.syncId, h.getRevision(), (short) s, (byte) 0, action, st, Int2ObjectMaps.emptyMap()));
            }
        }
        return out;
    }

    public static void send(int[] slots, SlotActionType action, int repeat, int delayMs) {
        if (running.get()) stop();
        if (!running.compareAndSet(false, true)) return;
        sched = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "BaoCrasher-PacketBuilder");
            t.setDaemon(true);
            return t;
        });
        final long[] idx = {0};
        final int total = slots.length * repeat;

        sched.scheduleWithFixedDelay(() -> {
            if (!running.get() || !PacketHelper.isConnected()) { stop(); return; }
            if (idx[0] >= total) { stop(); return; }
            final long step = idx[0]++;
            PacketHelper.onClient(() -> {
                if (mc.player == null) return;
                ScreenHandler h = mc.player.currentScreenHandler;
                if (h == null) return;
                int slot = slots[(int) (step % slots.length)];
                if (slot < 0 || slot >= h.slots.size()) return;
                ItemStack st = h.getSlot(slot).getStack();
                PacketCapture.sendBypass(new ClickSlotC2SPacket(
                    h.syncId, h.getRevision(), (short) slot, (byte) 0, action,
                    st, Int2ObjectMaps.emptyMap()));
            });
        }, 0, delayMs, TimeUnit.MILLISECONDS);
    }

    /** Mixed action sequence — alternate PICKUP / QUICK_MOVE / PICKUP_ALL / THROW. */
    public static void sendMixed(int slot, int delayMs) {
        SlotActionType[] acts = {
            SlotActionType.PICKUP, SlotActionType.QUICK_MOVE,
            SlotActionType.PICKUP_ALL, SlotActionType.THROW
        };
        if (running.get()) stop();
        if (!running.compareAndSet(false, true)) return;
        sched = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "BaoCrasher-PacketBuilder-Mix");
            t.setDaemon(true);
            return t;
        });
        final long[] idx = {0};
        final int total = 40;

        sched.scheduleWithFixedDelay(() -> {
            if (!running.get() || !PacketHelper.isConnected()) { stop(); return; }
            if (idx[0] >= total) { stop(); return; }
            final long step = idx[0]++;
            PacketHelper.onClient(() -> {
                if (mc.player == null) return;
                ScreenHandler h = mc.player.currentScreenHandler;
                if (h == null || slot < 0 || slot >= h.slots.size()) return;
                ItemStack st = h.getSlot(slot).getStack();
                SlotActionType act = acts[(int) (step % acts.length)];
                PacketCapture.sendBypass(new ClickSlotC2SPacket(
                    h.syncId, h.getRevision(), (short) slot, (byte) 0, act,
                    st, Int2ObjectMaps.emptyMap()));
            });
        }, 0, delayMs, TimeUnit.MILLISECONDS);
    }
}
