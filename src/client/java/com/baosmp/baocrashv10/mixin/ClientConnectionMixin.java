package com.baosmp.baocrashv10.mixin;

import com.baosmp.baocrashv10.modules.PacketCapture;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientConnection.class, remap = true)
public class ClientConnectionMixin {

    @Inject(method = "sendInternal", at = @At("HEAD"), cancellable = true, require = 0)
    private void bao$onOutgoing(Packet<?> packet, PacketCallbacks callbacks, CallbackInfo ci) {
        if (PacketCapture.observeOutgoing(packet)) ci.cancel();
    }

    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true, require = 0)
    private static void bao$onIncoming(Packet<?> packet, PacketListener listener, CallbackInfo ci) {
        if (PacketCapture.observeIncoming(packet)) ci.cancel();
    }
}