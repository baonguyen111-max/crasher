package com.baosmp.baocrashv10.helpers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;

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
        mc.player.networkHandler.sendChatCommand(command);
    }

    public static void sendChat(String message) {
        if (mc.player == null) return;
        mc.player.networkHandler.sendChatMessage(message);
    }

    public static void onClient(Runnable r) {
        if (mc.isOnThread()) r.run();
        else mc.execute(r);
    }
}
