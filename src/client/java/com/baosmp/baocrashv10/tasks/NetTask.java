package com.baosmp.baocrashv10.tasks;

public interface NetTask {
    String name();
    String description();
    String[] argNames();
    void run(String[] args);
}