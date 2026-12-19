package com.baosmp.baocrashv10.screen;

import com.baosmp.baocrashv10.modules.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CrashScreen extends Screen {

    private static final Identifier BANNER =
        Identifier.of("baocrash", "textures/ui/banner.png");

    private static final String[] TABS = {
        "CRASHER", "EXPLOIT", "BAN", "SPAM", "LAG", "NET", "DUPE", "PACKET"
    };

    private int tab = 0;

    public CrashScreen() { super(Text.literal("BaoCrasher")); }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;

        int tabW = 72;
        int totalW = tabW * TABS.length;
        int startX = cx - totalW / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            String label = (tab == i ? "\u00a7b" : "\u00a77") + TABS[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                tab = idx;
                clearAndInit();
            }).dimensions(startX + i * tabW, cy - 78, tabW - 4, 20).build());
        }

        switch (tab) {
            case 0 -> buildCrasher(cx, cy);
            case 1 -> buildExploit(cx, cy);
            case 2 -> buildBan(cx, cy);
            case 3 -> buildSpam(cx, cy);
            case 4 -> buildLag(cx, cy);
            case 5 -> buildNet(cx, cy);
            case 6 -> buildDupe(cx, cy);
            case 7 -> buildPacket(cx, cy);
        }
    }

    private void act(int x, int y, int w, String label, Runnable r) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label),
            b -> new Thread(r).start()).dimensions(x, y, w, 20).build());
    }

    private void buildCrasher(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "Vortex1", () -> CrashModules.vortex1(100, 10));
        act(rx, y, w, "Echo2", () -> CrashModules.echo2(50, 500, 10000, 10, 100)); y += 22;
        act(lx, y, w, "Banshee1", () -> CrashModules.banshee1(100, 32000));
        act(rx, y, w, "Onyx2", () -> CrashModules.onyx2(500, 5750, 10)); y += 22;
        act(lx, y, w, "Strong1", () -> CrashModules.strong1(100, 500, 50));
        act(rx, y, w, "Nova1", () -> CrashModules.nova1(100, 100, 500)); y += 22;
        act(lx, y, w, "Cipher1", () -> CrashModules.cipher1(100, 2048, 11, false));
        act(rx, y, w, "Cipher2", () -> CrashModules.cipher2(1000, 910, 100, 2000, 15)); y += 22;
        act(lx, y, w, "Cipher3", () -> CrashModules.cipher3(1000, 42, 0, 2048, 2000, 10));
        act(rx, y, w, "Smite1", () -> CrashModules.smite1(2102, 256, 256, 128, 1500, 10)); y += 22;
        act(lx, y, w, "Nexus1", () -> CrashModules.nexus1(1000, 2645, 11, 1, 1));
        act(rx, y, w, "Flare1", () -> CrashModules.flare1(100, 5000)); y += 22;
        act(lx, y, w, "Typhoon1", () -> CrashModules.typhoon1(100, 4192, 11));
        act(rx, y, w, "Void1", () -> CrashModules.void1(100, 5000)); y += 22;
        act(lx, y, w, "Shock1", () -> CrashModules.shock1(50, 100, 10));
        act(rx, y, w, "Test2", () -> CrashModules.test2(1000));
    }

    private void buildExploit(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "Bungee", () -> CrashModules.bungeeExploit(100, "velocity"));
        act(rx, y, w, "ForceOP", () -> CrashModules.forceOpExploit("backdoor")); y += 22;
        act(lx, y, w, "PV Exploit", () -> CrashModules.pvExploit(1, "velocity"));
        act(rx, y, w, "FAWE Exploit", CrashModules::faweExploit);
    }

    private void buildBan(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "SignBomb", () -> CrashModules.signBomb(20, 50));
        act(rx, y, w, "BookBan", () -> CrashModules.bookBan(100, 100, 30000)); y += 22;
        act(lx, y, w, "ChunkBan", () -> CrashModules.chunkBan(0, 0, 50));
    }

    private void buildSpam(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "PackSpam 100/10ms", () -> CrashModules.packSpam(100, 10, 200));
        act(rx, y, w, "PackSpam 500/5ms", () -> CrashModules.packSpam(500, 5, 200)); y += 22;
        act(lx, y, w, "SpamCmd", () -> CrashModules.packSpamCommand(500, 200));
        act(rx, y, w, "SpamBook", () -> CrashModules.packSpamBook(100, 100, 500));
    }

    private void buildLag(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "Soft NBT 50", () -> CrashModules.softNbtLag(50));
        act(rx, y, w, "Soft NBT 100", () -> CrashModules.softNbtLag(100)); y += 22;
        act(lx, y, w, "Soft Packet 50", () -> CrashModules.softPacketSpam(50, 50, 20));
        act(rx, y, w, "Soft Packet 100", () -> CrashModules.softPacketSpam(100, 25, 20)); y += 22;
        act(lx, y, w, "Soft Sign 20", () -> CrashModules.softSignSpam(20));
        act(rx, y, w, "Soft Sign 30", () -> CrashModules.softSignSpam(30)); y += 22;
        act(cx - 160, y, 310, "Measure Lag", () -> CrashModules.measureLag(10));
    }

    private void buildNet(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        String startLabel = NetLoad.isActive() ? "\u00a7c[ STOP PROFILE ]" : "\u00a7a[ START PROFILE ]";
        addDrawableChild(ButtonWidget.builder(Text.literal(startLabel), b -> {
            NetLoad.toggle(16, 30, 50, "full");
            clearAndInit();
        }).dimensions(cx - 160, y, 310, 22).build()); y += 26;
        act(lx, y, w, "Meta x16", () -> NetLoad.toggle(16, 20, 50, "meta"));
        act(rx, y, w, "Payload x16", () -> NetLoad.toggle(16, 20, 50, "payload")); y += 22;
        act(lx, y, w, "Text x16", () -> NetLoad.toggle(16, 10, 200, "text"));
        act(rx, y, w, "Query x16", () -> NetLoad.toggle(16, 20, 100, "query")); y += 22;
        act(lx, y, w, "Full x16", () -> NetLoad.toggle(16, 30, 50, "full"));
        addDrawableChild(ButtonWidget.builder(Text.literal("STOP ALL"),
            b -> { NetLoad.shutdown(); clearAndInit(); }).dimensions(rx, y, w, 20).build()); y += 22;
        act(lx, y, w, "KeepAlive run", () -> NetLoad.keepAliveRun(200, 5, 100));
        act(rx, y, w, "Sign run", () -> NetLoad.signRun(8, 40, 60)); y += 22;
        act(lx, y, w, "Book run", () -> NetLoad.bookRun(8, 80, 100, 1000));
        act(rx, y, w, "Meta run", () -> NetLoad.metaRun(8, 80, 40, 800));
    }

    private void buildDupe(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "Ghost Hold 0->5", () -> DupeEngine.ghostHold(0, 5));
        act(rx, y, w, "Delayed Close 5s", () -> DupeEngine.delayedClose(0, 5000)); y += 22;
        act(lx, y, w, "Reopen Desync", () -> DupeEngine.reopenDesync(0, 5));
        act(rx, y, w, "Revision Spoof", () -> DupeEngine.revisionSpoof(0, 1)); y += 22;
        act(lx, y, w, "Combo Dupe", () -> DupeEngine.comboDupe(0, 5));
        act(rx, y, w, "Queue Reconnect", () -> DupeEngine.queueForReconnect(0)); y += 22;
        act(lx, y, w, "Flush Pending", DupeEngine::flushPending);
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"),
            b -> { DupeEngine.reset(); clearAndInit(); }).dimensions(rx, y, w, 20).build());
    }

    private void buildPacket(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        addDrawableChild(ButtonWidget.builder(Text.literal("Start Capture"),
            b -> { PacketCapture.setCapture(true, true); clearAndInit(); }).dimensions(lx, y, w, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop Capture"),
            b -> { PacketCapture.setCapture(false, false); clearAndInit(); }).dimensions(rx, y, w, 20).build()); y += 22;
        act(lx, y, w, "Block Outgoing", () -> PacketCapture.setBlock(true, false));
        act(rx, y, w, "Block Incoming", () -> PacketCapture.setBlock(false, true)); y += 22;
        act(lx, y, w, "Replay ClickSlot x20", () -> PacketReplay.replayClickSlots(20));
        act(rx, y, w, "Replay All x50", () -> PacketReplay.replayAll(50)); y += 22;
        act(lx, y, w, "Fabricator PICKUP", () -> PacketFabricator.send(new int[]{0,1,2}, SlotActionType.PICKUP, 10, 100));
        act(rx, y, w, "Fabricator QUICK", () -> PacketFabricator.send(new int[]{0}, SlotActionType.QUICK_MOVE, 20, 50)); y += 22;
        act(lx, y, w, "STOP Fabricator", PacketFabricator::stop);
        act(rx, y, w, "Clear Capture", PacketCapture::clear); y += 22;
        act(cx - 160, y, 310, "DupeDB Full Scan", DupeDbProbe::fullScan);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, width, height, 0xCC000000);

        // Banner: vẽ nền theo tỉ lệ 21:9 (ảnh gốc), có fallback
        int bw = Math.min(width - 40, 420);
        int bh = (int) (bw / 2.33f);
        int bx = (width - bw) / 2;
        int by = Math.max(8, (height / 2 - 120) - bh);

        try {
            ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, BANNER, bx, by, 0f, 0f, bw, bh, bw, bh);
        } catch (Throwable ignored) {
            // thiếu ảnh → vẽ dải màu thay thế
            ctx.fill(bx, by, bx + bw, by + bh, 0x661E1B4B);
            ctx.drawCenteredTextWithShadow(textRenderer,
                "\u00a7dBaoCrasher", bx + bw / 2, by + bh / 2, 0xFFFFFF);
        }

        int cx = width / 2, cy = height / 2;
        ctx.fill(cx - 175, cy - 84, cx + 175, cy + 210, 0xDD0B0D10);
        ctx.renderOutline(cx - 175, cy - 84, 350, 294, 0xFF00FFFF);

        ctx.drawCenteredTextWithShadow(textRenderer,
            "\u00a7bBaoCrasher \u00a77| \u00a7fF4 to toggle",
            width / 2, by + bh + 4, 0xFFFFFF);

        super.render(ctx, mx, my, d);
    }

    @Override public boolean shouldPause() { return false; }
}
