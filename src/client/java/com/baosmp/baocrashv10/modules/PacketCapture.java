package com.baosmp.baocrashv10.modules;

import com.baosmp.baocrashv10.helpers.PacketHelper;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.*;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class PacketCapture {

    private static final int MAX = 512;
    private static final Deque<Packet<?>> outgoing = new ConcurrentLinkedQueue<>();
    private static final Deque<Packet<?>> incoming = new ConcurrentLinkedQueue<>();

    private static final AtomicBoolean captureOut = new AtomicBoolean(false);
    private static final AtomicBoolean captureIn  = new AtomicBoolean(false);
    private static final AtomicBoolean blockOut   = new AtomicBoolean(false);
    private static final AtomicBoolean blockIn    = new AtomicBoolean(false);

    private static final ThreadLocal<Boolean> bypass = ThreadLocal.withInitial(() -> false);

    public static void setCapture(boolean out, boolean in) { captureOut.set(out); captureIn.set(in); }
    public static void setBlock(boolean out, boolean in)   { blockOut.set(out);   blockIn.set(in); }

    public static boolean observeOutgoing(Packet<?> p) {
        if (bypass.get()) return false;
        if (captureOut.get()) push(outgoing, p);
        return blockOut.get();
    }

    public static boolean observeIncoming(Packet<?> p) {
        if (captureIn.get()) push(incoming, p);
        return blockIn.get();
    }

    private static void push(Deque<Packet<?>> q, Packet<?> p) {
        synchronized (q) {
            if (q.size() >= MAX) q.pollFirst();
            q.addLast(p);
        }
    }

    public static List<Packet<?>> snapshotOut() { return new ArrayList<>(outgoing); }
    public static List<Packet<?>> snapshotIn()  { return new ArrayList<>(incoming); }
    public static void clear() { outgoing.clear(); incoming.clear(); }

    public static void sendBypass(Packet<?> p) {
        bypass.set(true);
        try { PacketHelper.send(p); }
        finally { bypass.set(false); }
    }

    public static boolean isInventoryPacket(Packet<?> p) {
        return p instanceof ClickSlotC2SPacket
            || p instanceof CreativeInventoryActionC2SPacket
            || p instanceof CloseHandledScreenC2SPacket
            || p instanceof ButtonClickC2SPacket;
    }
}