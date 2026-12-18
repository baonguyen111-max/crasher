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
        if (mc.player == null) return 0;
        List<Packet<?>> all = PacketCapture.snapshotOut();
        int sent = 0;
        for (Packet<?> p : all) {
            if (sent >= max) break;
            if (p instanceof ClickSlotC2SPacket old) {
                ScreenHandler h = mc.player.currentScreenHandler;
                ItemStack st = h.getSlot(old.getSlot()).getStack();
                ClickSlotC2SPacket fresh = new ClickSlotC2SPacket(
                    h.syncId, h.getRevision(),
                    old.getSlot(), old.getButton(), old.getAction(),
                    st, Int2ObjectMaps.emptyMap());
                PacketCapture.sendBypass(fresh);
                sent++;
            }
        }
        return sent;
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