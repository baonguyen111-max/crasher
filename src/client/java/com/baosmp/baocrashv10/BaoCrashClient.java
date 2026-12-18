package com.baosmp.baocrashv10;

import com.baosmp.baocrashv10.modules.*;
import com.baosmp.baocrashv10.screen.PanelScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BaoCrashClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.baocrash.open",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            "category.baocrash"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PanelScreen());
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            WorkerPool.shutdown();
            NetProfile.shutdown();
            PacketBuilder.stop();
            InvSync.reset();
            PacketCapture.clear();
            PacketCapture.setCapture(false, false);
            PacketCapture.setBlock(false, false);
        });
    }
}