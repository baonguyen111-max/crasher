package com.baosmp.baocrashv10.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * PanelScreen — main UI (stub, full impl ở phần 4).
 */
public class PanelScreen extends Screen {
    public PanelScreen() { super(Text.literal("BaoCrasher")); }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0xCC000000);
        super.render(ctx, mx, my, delta);
    }
    @Override public boolean shouldPause() { return false; }
}