package com.baosmp.baocrashv10.tasks;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.util.math.BlockPos;

public class TaskSigner1 implements NetTask {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    @Override public String name() { return "Signer1"; }
    @Override public String description() { return "Sign text update burst [1.21.x]"; }
    @Override public String[] argNames() { return new String[]{"packets"}; }

    @Override
    public void run(String[] args) {
        int packets = args.length > 0 ? Integer.parseInt(args[0]) : 100;
        PacketHelper.onClient(() -> {
            if (mc.player == null) return;
            BlockPos pos = mc.player.getBlockPos();
            String[] lines = {
                "{text:bao on top}", "{text:bao top}",
                "{text:bao on top}", "{text:bao top}"
            };
            for (int i = 0; i < packets; i++) {
                PacketHelper.send(new UpdateSignC2SPacket(pos, true, lines[0], lines[1], lines[2], lines[3]));
            }
        });
    }
}