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

/**
 * InvSync — inventory sync test utilities.
 * Simulates client/server state lag to test inventory consistency.
 */
public class InvSync {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final AtomicBoolean active = new AtomicBoolean(true);

    private static ScheduledExecutorService queue;
    private static final List<Runnable> delayed = new ArrayList<>();
    private static volatile ScreenHandler storedHandler;
    private static volatile boolean delayMode = false;

    private static synchronized ScheduledExecutorService q() {
        if (queue == null || queue.isShutdown()) {
            queue = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "BaoCrasher-InvSync");
                t.setDaemon(true);
                return t;
            });
        }
        return queue;
    }

    public static void enable()  { active.set(true); }
    public static void disable() { active.set(false); delayed.clear(); }
    public static boolean isActive() { return active.get(); }

    public static void queuePacket(Runnable r, long delayMs) {
        if (!active.get()) return;
        q().schedule(r, delayMs, TimeUnit.MILLISECONDS);
    }

    public static void saveGui() {
        PacketHelper.onClient(() -> {
            if (mc.currentScreen == null || mc.player == null) return;
            storedHandler = mc.player.currentScreenHandler;
        });
    }

    /**
     * Emits PICKUP src, then PICKUP dst, then closes UI client-side without a close packet.
     */
    public static void ghostHold(int srcSlot, int dstSlot) {
        if (!active.get()) return;
        PacketHelper.onClient(() -> {
            if (mc.player == null || mc.currentScreen == null) return;
            ScreenHandler h = mc.player.currentScreenHandler;
            if (h == null) return;
            storedHandler = h;
            if (srcSlot < 0 || srcSlot >= h.slots.size()) return;
            ItemStack stack = h.getSlot(srcSlot).getStack();
            if (stack.isEmpty()) return;
            final int syncId = h.syncId;
            final int rev = h.getRevision();

            PacketHelper.send(new ClickSlotC2SPacket(syncId, rev, srcSlot, 0,
                SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));

            queuePacket(() -> PacketHelper.onClient(() -> {
                if (dstSlot < 0 || dstSlot >= h.slots.size()) return;
                PacketHelper.send(new ClickSlotC2SPacket(syncId, h.getRevision(), dstSlot, 0,
                    SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));
                queuePacket(() -> PacketHelper.onClient(() -> {
                    if (mc.player != null && mc.currentScreen != null) {
                        mc.player.currentScreenHandler = mc.player.playerScreenHandler;
                        mc.setScreen(null);
                    }
                }), 80);
            }), 60);
        });
    }

    /**
     * Emits PICKUP then delays the close packet.
     */
    public static void delayedClose(int srcSlot, int delayMs) {
        if (!active.get()) return;
        final int[] syncOut = {0};
        PacketHelper.onClient(() -> {
            if (mc.player == null || mc.currentScreen == null) return;
            ScreenHandler h = mc.player.currentScreenHandler;
            if (h == null) return;
            syncOut[0] = h.syncId;
            if (srcSlot >= 0 && srcSlot < h.slots.size()) {
                ItemStack stack = h.getSlot(srcSlot).getStack();
                if (!stack.isEmpty()) {
                    PacketHelper.send(new ClickSlotC2SPacket(h.syncId, h.getRevision(),
                        srcSlot, 0, SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));
                }
            }
        });
        queuePacket(() -> PacketHelper.send(new CloseHandledScreenC2SPacket(syncOut[0])), delayMs);
    }

    /**
     * Emits ClickSlot with an older revision value.
     */
    public static void revisionSpoof(int slot, int revOffset) {
        PacketHelper.onClient(() -> {
            if (mc.player == null || mc.currentScreen == null) return;
            ScreenHandler h = mc.player.currentScreenHandler;
            if (h == null || slot < 0 || slot >= h.slots.size()) return;
            ItemStack st = h.getSlot(slot).getStack();
            if (st.isEmpty()) return;
            int oldRev = h.getRevision() - revOffset;
            PacketHelper.send(new ClickSlotC2SPacket(
                h.syncId, oldRev, slot, 0, SlotActionType.PICKUP, st, Int2ObjectMaps.emptyMap()));
        });
    }

    /**
     * Close UI client-side then re-open the same handler.
     */
    public static void reopenDesync(int slotA, int slotB) {
        if (mc.player == null) return;
        PacketHelper.onClient(() -> {
            ScreenHandler h = mc.player.currentScreenHandler;
            if (h == null) return;
            int syncId = h.syncId, rev = h.getRevision();
            storedHandler = h;
            if (slotA >= 0 && slotA < h.slots.size()) {
                ItemStack stA = h.getSlot(slotA).getStack();
                if (!stA.isEmpty()) {
                    PacketHelper.send(new ClickSlotC2SPacket(
                        syncId, rev, slotA, 0, SlotActionType.PICKUP, stA, Int2ObjectMaps.emptyMap()));
                }
            }
            if (mc.currentScreen != null) mc.setScreen(null);
            queuePacket(() -> PacketHelper.onClient(() -> {
                if (mc.player != null && storedHandler != null) {
                    mc.player.currentScreenHandler = storedHandler;
                }
                queuePacket(() -> PacketHelper.onClient(() -> {
                    if (storedHandler == null) return;
                    if (slotB >= 0 && slotB < storedHandler.slots.size()) {
                        ItemStack stB = storedHandler.getSlot(slotB).getStack();
                        if (!stB.isEmpty()) {
                            PacketHelper.send(new ClickSlotC2SPacket(
                                syncId, rev, slotB, 0, SlotActionType.PICKUP, stB, Int2ObjectMaps.emptyMap()));
                        }
                    }
                }), 40);
            }), 100);
        });
    }

    /**
     * Queue a ClickSlot for later — call flushPending() after reconnect.
     */
    public static void queueReconnect(int slot) {
        PacketHelper.onClient(() -> {
            if (mc.player == null || mc.currentScreen == null) return;
            ScreenHandler h = mc.player.currentScreenHandler;
            if (h == null || slot < 0 || slot >= h.slots.size()) return;
            ItemStack st = h.getSlot(slot).getStack();
            if (st.isEmpty()) return;
            final int syncId = h.syncId, rev = h.getRevision();
            delayed.add(() -> PacketHelper.send(new ClickSlotC2SPacket(
                syncId, rev, slot, 0, SlotActionType.PICKUP, st, Int2ObjectMaps.emptyMap())));
            delayMode = true;
        });
    }

    public static void flushPending() {
        if (!delayMode) return;
        List<Runnable> copy = new ArrayList<>(delayed);
        delayed.clear();
        delayMode = false;
        for (Runnable r : copy) {
            try { r.run(); } catch (RuntimeException e) {
                System.err.println("[InvSync] flush: " + e);
            }
        }
    }

    /**
     * Combo — ghostHold + reopen + multiple revision spoofs.
     */
    public static void combo(int srcSlot, int dstSlot) {
        ghostHold(srcSlot, dstSlot);
        queuePacket(() -> reopenDesync(srcSlot, dstSlot), 1500);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            queuePacket(() -> revisionSpoof(srcSlot, 1 + idx), 2000 + idx * 200);
        }
    }

    public static void reset() {
        delayed.clear();
        storedHandler = null;
        delayMode = false;
    }
}