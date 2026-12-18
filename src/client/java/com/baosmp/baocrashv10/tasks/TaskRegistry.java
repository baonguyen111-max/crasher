package com.baosmp.baocrashv10.tasks;

import java.util.ArrayList;
import java.util.List;

public class TaskRegistry {

    private static final List<NetTask> tasks = new ArrayList<>();
    private static boolean loaded = false;

    public static void ensureLoaded() {
        if (loaded) return;
        loaded = true;

        tasks.add(new TaskSigner1());
        tasks.add(new TaskSigner2());
        tasks.add(new TaskBook1());
        tasks.add(new TaskBook2());
        tasks.add(new TaskSlot1());
        tasks.add(new TaskSlot2());
        tasks.add(new TaskEdit1());
        tasks.add(new TaskMeta1());
    }

    public static List<NetTask> all() {
        ensureLoaded();
        return tasks;
    }

    public static NetTask byName(String name) {
        ensureLoaded();
        for (NetTask t : tasks) {
            if (t.name().equalsIgnoreCase(name)) return t;
        }
        return null;
    }
}