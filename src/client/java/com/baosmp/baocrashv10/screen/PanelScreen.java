package com.baosmp.baocrashv10.screen;

import com.baosmp.baocrashv10.helpers.PayloadHelper;
import com.baosmp.baocrashv10.modules.*;
import com.baosmp.baocrashv10.tasks.NetTask;
import com.baosmp.baocrashv10.tasks.TaskRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class PanelScreen extends Screen {

    private static final Identifier BANNER =
        Identifier.of("baocrash", "textures/ui/banner.png");

    private static final String[] TABS = {
        "CRASHER", "EXPLOIT", "BAN", "SPAM", "LAG", "NET", "DUPE", "PACKET"
    };

    private static final long COOLDOWN_MS = 900L;
    private static final Map<String, Long> lastPress = new HashMap<>();

    private int tab = 0;

    public PanelScreen() { super(Text.literal("BaoCrasher")); }

    private boolean canRun(String id) {
        long now = System.currentTimeMillis();
        Long prev = lastPress.get(id);
        if (prev != null && now - prev < COOLDOWN_MS) return false;
        lastPress.put(id, now);
        return true;
    }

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

    private void act(int x, int y, int w, String id, String label, Runnable r) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            if (!canRun(id)) return;
            MinecraftClient.getInstance().execute(r);
        }).dimensions(x, y, w, 20).build());
    }

    private void buildCrasher(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "vortex1", "Vortex1", () -> LoadModules.vortex1(100, 10));
        act(rx, y, w, "echo2", "Echo2", () -> LoadModules.echo2(50, 500, 10000, 10, 100)); y += 22;
        act(lx, y, w, "banshee1", "Banshee1", () -> LoadModules.banshee1(100, 32000));
        act(rx, y, w, "onyx2", "Onyx2", () -> LoadModules.onyx2(500, 5750, 10)); y += 22;
        act(lx, y, w, "strong1", "Strong1", () -> LoadModules.strong1(100, 500, 50));
        act(rx, y, w, "nova1", "Nova1", () -> LoadModules.nova1(100, 100, 500)); y += 22;
        act(lx, y, w, "cipher1", "Cipher1", () -> LoadModules.cipher1(100, 2048, 11, false));
        act(rx, y, w, "cipher2", "Cipher2", () -> LoadModules.cipher2(1000, 910, 100, 2000, 15)); y += 22;
        act(lx, y, w, "cipher3", "Cipher3", () -> LoadModules.cipher3(1000, 42, 0, 2048, 2000, 10));
        act(rx, y, w, "smite1", "Smite1", () -> LoadModules.smite1(2102, 256, 256, 128, 1500, 10)); y += 22;
        act(lx, y, w, "nexus1", "Nexus1", () -> LoadModules.nexus1(1000, 2645, 11, 1, 1));
        act(rx, y, w, "flare1", "Flare1", () -> LoadModules.flare1(100, 5000)); y += 22;
        act(lx, y, w, "typhoon1", "Typhoon1", () -> LoadModules.typhoon1(100, 4192, 11));
        act(rx, y, w, "void1", "Void1", () -> LoadModules.void1(100, 5000)); y += 22;
        act(lx, y, w, "shock1", "Shock1", () -> LoadModules.shock1(50, 100, 10));
        act(rx, y, w, "test2", "Test2", () -> LoadModules.test2(1000));
    }

    private void buildExploit(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "bungee", "Bungee", () -> LoadModules.bungeeExploit(100, "velocity"));
        act(rx, y, w, "forceop", "ForceOP", () -> LoadModules.forceOpExploit("backdoor")); y += 22;
        act(lx, y, w, "pv", "PV Exploit", () -> LoadModules.pvExploit(1, "velocity"));
        act(rx, y, w, "fawe", "FAWE Exploit", LoadModules::faweExploit);
    }

    private void buildBan(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "signbomb", "SignBomb", () -> LoadModules.signBomb(20, 50));
        act(rx, y, w, "bookban", "BookBan", () -> LoadModules.bookBan(100, 100, 30000)); y += 22;
        act(lx, y, w, "chunkban", "ChunkBan", () -> LoadModules.chunkBan(0, 0, 50));
    }

    private void buildSpam(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "spam1", "PackSpam 100/10ms", () -> LoadModules.packSpam(100, 10, 200));
        act(rx, y, w, "spam2", "PackSpam 500/5ms", () -> LoadModules.packSpam(500, 5, 200)); y += 22;
        act(lx, y, w, "spamcmd", "SpamCmd", () -> LoadModules.packSpamCommand(500, 200));
        act(rx, y, w, "spambook", "SpamBook", () -> LoadModules.packSpamBook(100, 100, 500));
    }

    private void buildLag(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "nbt50", "Soft NBT 50", () -> LoadModules.softNbtLag(50));
        act(rx, y, w, "nbt100", "Soft NBT 100", () -> LoadModules.softNbtLag(100)); y += 22;
        act(lx, y, w, "pkt50", "Soft Packet 50", () -> LoadModules.softPacketSpam(50, 50, 20));
        act(rx, y, w, "pkt100", "Soft Packet 100", () -> LoadModules.softPacketSpam(100, 25, 20)); y += 22;
        act(lx, y, w, "sgn20", "Soft Sign 20", () -> LoadModules.softSignSpam(20));
        act(rx, y, w, "sgn30", "Soft Sign 30", () -> LoadModules.softSignSpam(30)); y += 22;
        act(cx - 160, y, 310, "measurelag", "Measure Lag", () -> LoadModules.measureLag(10));
    }

    private void buildNet(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;

        String wpLabel = WorkerPool.isActive() ? "\u00a7c[ STOP WORKERS ]" : "\u00a7a[ START WORKERS ]";
        addDrawableChild(ButtonWidget.builder(Text.literal(wpLabel), b -> {
            if (!canRun("wp_toggle")) return;
            WorkerPool.start(16, 30, 50, "full");
            clearAndInit();
        }).dimensions(cx - 160, y, 310, 22).build()); y += 26;

        act(lx, y, w, "wp_item",    "WP Item x16",    () -> WorkerPool.start(16, 20, 50, "item"));
        act(rx, y, w, "wp_payload", "WP Payload x16", () -> WorkerPool.start(16, 20, 50, "payload")); y += 22;
        act(lx, y, w, "wp_text",    "WP Text x16",    () -> WorkerPool.start(16, 10, 200, "text"));
        act(rx, y, w, "wp_query",   "WP Query x16",   () -> WorkerPool.start(16, 20, 100, "query")); y += 22;
        act(lx, y, w, "wp_sign",    "WP Sign x16",    () -> WorkerPool.start(16, 10, 150, "sign"));
        act(rx, y, w, "wp_mixed",   "WP Mixed x16",   () -> WorkerPool.start(16, 20, 80, "mixed")); y += 22;
        act(lx, y, w, "wp_full",    "WP Full x16",    () -> WorkerPool.start(16, 30, 50, "full"));
        addDrawableChild(ButtonWidget.builder(Text.literal("STOP WORKERS"), b -> {
            WorkerPool.shutdown();
            clearAndInit();
        }).dimensions(rx, y, w, 20).build()); y += 22;

        act(lx, y, w, "wp_batch", "Burst Batch", () -> WorkerPool.burstBatch(8, 100, 10, 100));
        act(rx, y, w, "wp_bsign", "Burst Sign",  () -> WorkerPool.burstSign(8, 40, 3)); y += 22;
        act(lx, y, w, "wp_bbook", "Burst Book",  () -> WorkerPool.burstBook(8, 80, 50, 200));
        act(rx, y, w, "wp_bitem", "Burst Item",  () -> WorkerPool.burstItem(8, 80, 40, 800)); y += 26;

        String npLabel = NetProfile.isActive() ? "\u00a7c[ STOP PROFILE ]" : "\u00a7a[ START PROFILE ]";
        addDrawableChild(ButtonWidget.builder(Text.literal(npLabel), b -> {
            if (!canRun("np_toggle")) return;
            NetProfile.toggle(16, 30, 50, "full");
            clearAndInit();
        }).dimensions(cx - 160, y, 310, 22).build()); y += 26;
        act(lx, y, w, "np_ka", "KeepAlive run", () -> NetProfile.keepAliveRun(200, 5, 100));
        act(rx, y, w, "np_sign", "Sign run", () -> NetProfile.signRun(8, 40, 60));
    }

    private void buildDupe(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        act(lx, y, w, "ghost", "Ghost Hold 0->5", () -> InvSync.ghostHold(0, 5));
        act(rx, y, w, "dclose", "Delayed Close 5s", () -> InvSync.delayedClose(0, 5000)); y += 22;
        act(lx, y, w, "rev", "Revision Spoof", () -> InvSync.revisionSpoof(0, 1));
        act(rx, y, w, "combo", "Combo", () -> InvSync.combo(0, 5)); y += 22;
        act(lx, y, w, "qrc", "Queue Reconnect", () -> InvSync.queueReconnect(0));
        act(rx, y, w, "flush", "Flush Pending", InvSync::flushPending); y += 22;
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            if (!canRun("dupe_reset")) return;
            InvSync.reset();
            clearAndInit();
        }).dimensions(lx, y, 310, 20).build()); y += 26;

        // Tasks từ Xynis Proxy
        act(lx, y, w, "t_s1", "Signer1", () -> runTask("Signer1", "100")); y += 22;
        act(lx, y, w, "t_s2", "Signer2", () -> runTask("Signer2", "100", "500"));
        act(rx, y, w, "t_b1", "Book1", () -> runTask("Book1", "100", "500", "50", "1500", "10")); y += 22;
        act(lx, y, w, "t_b2", "Book2", () -> runTask("Book2", "100", "500", "50", "1500", "10"));
        act(rx, y, w, "t_sl1", "Slot1", () -> runTask("Slot1", "100", "500", "50", "1500", "10")); y += 22;
        act(lx, y, w, "t_sl2", "Slot2", () -> runTask("Slot2", "100", "500", "50", "1500", "10"));
        act(rx, y, w, "t_e1", "Edit1", () -> runTask("Edit1", "100", "50", "200", "LEGACY")); y += 22;
        act(lx, y, w, "t_m1", "Meta1", () -> runTask("Meta1", "50", "default"));
    }

    private void runTask(String name, String... args) {
        NetTask t = TaskRegistry.byName(name);
        if (t == null) return;
        try { t.run(args); }
        catch (Exception e) { System.err.println("[Panel] task " + name + ": " + e); }
    }

    private void buildPacket(int cx, int cy) {
        int lx = cx - 160, rx = cx + 8, w = 150, y = cy - 52;
        addDrawableChild(ButtonWidget.builder(Text.literal("Start Capture"), b -> {
            if (!canRun("cap_start")) return;
            PacketCapture.setCapture(true, true);
            clearAndInit();
        }).dimensions(lx, y, w, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop Capture"), b -> {
            if (!canRun("cap_stop")) return;
            PacketCapture.setCapture(false, false);
            clearAndInit();
        }).dimensions(rx, y, w, 20).build()); y += 22;
        act(lx, y, w, "blk_out", "Block Outgoing", () -> PacketCapture.setBlock(true, false));
        act(rx, y, w, "blk_in", "Block Incoming", () -> PacketCapture.setBlock(false, true)); y += 22;
        act(lx, y, w, "rpl20", "Replay ClickSlot x20", () -> PacketReplay.replayClickSlots(20));
        act(rx, y, w, "rplall", "Replay All x50", () -> PacketReplay.replayAll(50)); y += 22;
        act(lx, y, w, "fab_pick", "Builder PICKUP", () -> PacketBuilder.send(new int[]{0,1,2}, SlotActionType.PICKUP, 10, 100));
        act(rx, y, w, "fab_quick", "Builder QUICK", () -> PacketBuilder.send(new int[]{0}, SlotActionType.QUICK_MOVE, 20, 50)); y += 22;
        act(lx, y, w, "fab_mix", "Builder Mixed", () -> PacketBuilder.sendMixed(0, 100));
        act(rx, y, w, "fab_stop", "STOP Builder", PacketBuilder::stop); y += 22;
        act(lx, y, w, "cap_clear", "Clear Capture", PacketCapture::clear);
        act(cx - 160, y, 310, "probe_scan", "Plugin Scan", PluginProbe::fullScan); y += 22;

        // Payload fallback control
        y += 4;
        addDrawableChild(ButtonWidget.builder(Text.literal(
            PayloadHelper.isCustomAvailable() ? "\u00a7aCustom: ON" : "\u00a7cCustom: FALLBACK"),
            b -> {
                if (!canRun("payload_toggle")) return;
                if (PayloadHelper.isCustomAvailable()) PayloadHelper.forceFallback();
                else PayloadHelper.resetCustom();
                clearAndInit();
            }).dimensions(lx, y, w, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fallbacks: " + PayloadHelper.getFallbackCount()),
            b -> {}).dimensions(rx, y, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float d) {
        ctx.fill(0, 0, width, height, 0xCC000000);

        int bw = Math.min(width - 40, 420);
        int bh = (int) (bw / 2.33f);
        int bx = (width - bw) / 2;
        int by = Math.max(8, (height / 2 - 120) - bh);

        try {
            ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, BANNER, bx, by, 0f, 0f, bw, bh, bw, bh);
        } catch (RuntimeException e) {
            ctx.fill(bx, by, bx + bw, by + bh, 0x661E1B4B);
            ctx.drawCenteredTextWithShadow(textRenderer,
                "\u00a7dBaoCrasher", bx + bw / 2, by + bh / 2, 0xFFFFFF);
        }

        int cx = width / 2, cy = height / 2;
        ctx.fill(cx - 175, cy - 84, cx + 175, cy + 210, 0xDD0B0D10);
        ctx.drawBorder(cx - 175, cy - 84, 350, 294, 0xFF00FFFF);

        ctx.drawCenteredTextWithShadow(textRenderer,
            "\u00a7bBaoCrasher \u00a77| \u00a7fF4 to toggle",
            width / 2, by + bh + 4, 0xFFFFFF);

        super.render(ctx, mx, my, d);
    }

    @Override public boolean shouldPause() { return false; }
}
