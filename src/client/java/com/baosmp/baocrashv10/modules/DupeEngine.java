package com.baosmp.baocrashv10.modules;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class DupeEngine {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final AtomicBoolean engineActive = new AtomicBoolean(false);
    private static final ScheduledExecutorService queue =
        Executors.newSingleThreadScheduledExecutor();

    private static final List<Runnable> delayedUIPackets = new ArrayList<>();
    private static ScreenHandler storedScreenHandler;
    private static boolean delayUIPackets = false;

    public static void enable()  { engineActive.set(true); }
    public static void disable() { engineActive.set(false); delayedUIPackets.clear(); }
    public static boolean isActive() { return engineActive.get(); }

    public static void queuePacket(Runnable r, long delayMs) {
        if (!engineActive.get()) return;
        queue.schedule(r, delayMs, TimeUnit.MILLISECONDS);
    }

    public static void saveGui() {
        if (mc.currentScreen == null || mc.player == null) return;
        storedScreenHandler = mc.player.currentScreenHandler;
    }

    public static void restoreGui() {
        if (storedScreenHandler == null || mc.player == null) return;
        mc.player.currentScreenHandler = storedScreenHandler;
    }

    public static void ghostHold(int srcSlot, int dstSlot) {
        if (mc.player == null || mc.currentScreen == null) return;
        saveGui();
        ScreenHandler h = mc.player.currentScreenHandler;
        ItemStack stack = h.getSlot(srcSlot).getStack();
        if (stack.isEmpty()) return;

        PacketHelper.send(new ClickSlotC2SPacket(
            h.syncId, h.getRevision(), srcSlot, 0,
            SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));

        queuePacket(() -> {
            PacketHelper.send(new ClickSlotC2SPacket(
                h.syncId, h.getRevision(), dstSlot, 0,
                SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));
            queuePacket(() -> {
                if (mc.currentScreen != null) {
                    mc.player.currentScreenHandler = mc.player.playerScreenHandler;
                    mc.setScreen(null);
                }
            }, 80);
        }, 60);
    }

    public static void delayedClose(int srcSlot, int delayMs) {
        if (mc.player == null || mc.currentScreen == null) return;
        ScreenHandler h = mc.player.currentScreenHandler;
        int syncId = h.syncId;
        ItemStack stack = h.getSlot(srcSlot).getStack();
        if (!stack.isEmpty()) {
            PacketHelper.send(new ClickSlotC2SPacket(
                syncId, h.getRevision(), srcSlot, 0,
                SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));
        }
        queuePacket(() -> PacketHelper.send(new CloseHandledScreenC2SPacket(syncId)), delayMs);
    }

    public static void reopenDesync(int slotA, int slotB) {
        if (mc.player == null) return;
        ScreenHandler h = mc.player.currentScreenHandler;
        int syncId = h.syncId, rev = h.getRevision();
        saveGui();
        ItemStack stA = h.getSlot(slotA).getStack();
        if (!stA.isEmpty()) {
            PacketHelper.send(new ClickSlotC2SPacket(
                syncId, rev, slotA, 0, SlotActionType.PICKUP, stA, Int2ObjectMaps.emptyMap()));
        }
        if (mc.currentScreen != null) mc.setScreen(null);
        queuePacket(() -> {
            restoreGui();
            if (mc.player != null && storedScreenHandler != null) {
                mc.player.currentScreenHandler = storedScreenHandler;
            }
            queuePacket(() -> {
                ItemStack stB = storedScreenHandler != null
                    ? storedScreenHandler.getSlot(slotB).getStack()
                    : ItemStack.EMPTY;
                if (!stB.isEmpty()) {
                    PacketHelper.send(new ClickSlotC2SPacket(
                        syncId, rev, slotB, 0,
                        SlotActionType.PICKUP, stB, Int2ObjectMaps.emptyMap()));
                }
            }, 40);
        }, 100);
    }

    public static void revisionSpoof(int slot, int revOffset) {
        if (mc.player == null || mc.currentScreen == null) return;
        ScreenHandler h = mc.player.currentScreenHandler;
        int oldRev = h.getRevision() - revOffset;
        ItemStack st = h.getSlot(slot).getStack();
        if (st.isEmpty()) return;
        PacketHelper.send(new ClickSlotC2SPacket(
            h.syncId, oldRev, slot, 0, SlotActionType.PICKUP, st, Int2ObjectMaps.emptyMap()));
    }

    public static void queueForReconnect(int slot) {
        if (mc.player == null || mc.currentScreen == null) return;
        ScreenHandler h = mc.player.currentScreenHandler;
        int syncId = h.syncId, rev = h.getRevision();
        ItemStack st = h.getSlot(slot).getStack();
        if (st.isEmpty()) return;
        delayedUIPackets.add(() -> PacketHelper.send(new ClickSlotC2SPacket(
            syncId, rev, slot, 0, SlotActionType.PICKUP, st, Int2ObjectMaps.emptyMap())));
        delayUIPackets = true;
    }

    public static void flushPending() {
        if (!delayUIPackets) return;
        for (Runnable r : delayedUIPackets) {
            try { r.run(); } catch (Throwable ignored) {}
        }
        delayedUIPackets.clear();
        delayUIPackets = false;
    }

    public static void comboDupe(int srcSlot, int dstSlot) {
        if (mc.player == null || mc.currentScreen == null) return;
        ghostHold(srcSlot, dstSlot);
        queuePacket(() -> reopenDesync(srcSlot, dstSlot), 1500);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            queuePacket(() -> revisionSpoof(srcSlot, 1 + idx), 2000 + idx * 200);
        }
    }

    public static void reset() {
        delayedUIPackets.clear();
        storedScreenHandler = null;
        delayUIPackets = false;
    }
}