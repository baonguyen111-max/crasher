package com.baosmp.baocrashv10.helpers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;

import java.time.Instant;

public class PacketHelper {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static void send(Packet<?> packet) {
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection().isOpen()) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }

    public static boolean isConnected() {
        return mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection().isOpen();
    }

    public static void sendCmd(String command) {
        if (mc.player == null) return;
        mc.player.networkHandler.sendCommand(command);
    }

    public static void sendChat(String message) {
        if (mc.player == null) return;
        mc.player.networkHandler.sendChatMessage(message);
    }

    public static void sendSignedChat(String message) {
        if (mc.player == null) return;
        try {
            mc.player.networkHandler.sendPacket(
                new ChatMessageC2SPacket(message, Instant.now(), 0L, null, 0));
        } catch (Throwable ignored) {}
    }
}