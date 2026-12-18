package com.baosmp.baocrashv10.modules;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;

import java.util.List;

public class PacketReplay {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static int replayClickSlots(int max) {
        final int[] sent = {0};
        Runnable r = () -> {
            if (mc.player == null) return;
            ScreenHandler h = mc.player.currentScreenHandler;
            if (h == null) return;
            List<Packet<?>> all = PacketCapture.snapshotOut();
            for (Packet<?> p : all) {
                if (sent[0] >= max) break;
                if (p instanceof ClickSlotC2SPacket old) {
                    int slot = old.getSlot();
                    ItemStack st = (slot >= 0 && slot < h.slots.size())
                        ? h.getSlot(slot).getStack() : ItemStack.EMPTY;
                    ClickSlotC2SPacket fresh = new ClickSlotC2SPacket(
                        h.syncId, h.getRevision(),
                        slot, old.getButton(), old.getAction(),
                        st, Int2ObjectMaps.emptyMap());
                    PacketCapture.sendBypass(fresh);
                    sent[0]++;
                }
            }
        };
        if (mc.isOnThread()) r.run(); else mc.execute(r);
        return sent[0];
    }

    public static int replayAll(int max) {
        List<Packet<?>> all = PacketCapture.snapshotOut();
        int sent = 0;
        for (Packet<?> p : all) {
            if (sent >= max) break;
            PacketCapture.sendBypass(p);
            sent++;
        }
        return sent;
    }
}