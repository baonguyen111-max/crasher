package com.baosmp.baocrashv10.mixin;

import com.baosmp.baocrashv10.modules.DupeDbProbe;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onCommandSuggestions", at = @At("HEAD"))
    private void bao$onSuggestions(CommandSuggestionsS2CPacket packet, CallbackInfo ci) {
        try {
            var matches = packet.getSuggestions();
            // CommandSuggestionsS2CPacket.getSuggestions() trả về Suggestions
            // Suggestions có method getSuggestions() -> List<String>
            DupeDbProbe.onSuggestions(packet.getCompletionId(),
                (java.util.Collection<String>) matches.getClass()
                    .getMethod("getSuggestions").invoke(matches));
        } catch (Throwable ignored) {}
    }
}