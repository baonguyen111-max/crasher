package com.baosmp.baocrashv10.helpers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.MinecraftClient;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ProfileHelper — stores & loads account entries (offline names / tokens).
 * Minimal implementation without external auth dependencies.
 */
public class ProfileHelper {

    public static final List<SavedProfile> profiles = new ArrayList<>();
    private final Gson gson = new Gson();
    private final File file = new File(MinecraftClient.getInstance().runDirectory, "profiles.json");

    public static class SavedProfile {
        public String username;
        public String data;
        public ProfileType type;

        public SavedProfile() {}
        public SavedProfile(String username, String data, ProfileType type) {
            this.username = username;
            this.data = data;
            this.type = type;
        }
    }

    public enum ProfileType { MICROSOFT, OFFLINE }

    public List<String> getNames() {
        return profiles.stream().map(p -> p.username).collect(Collectors.toList());
    }

    public String getToken(String name) {
        return profiles.stream()
            .filter(p -> p.username.equalsIgnoreCase(name))
            .findFirst()
            .map(p -> p.data)
            .orElse(null);
    }

    public void add(String name, String token, ProfileType type) {
        remove(name);
        profiles.add(new SavedProfile(name, token, type));
        save();
    }

    public void save() {
        try (Writer w = new FileWriter(file)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(profiles, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!file.exists()) return;
        try (Reader r = new FileReader(file)) {
            Type listType = new TypeToken<List<SavedProfile>>() {}.getType();
            List<SavedProfile> loaded = gson.fromJson(r, listType);
            if (loaded != null) {
                profiles.clear();
                profiles.addAll(loaded);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void remove(String username) {
        profiles.removeIf(p -> p.username.equalsIgnoreCase(username));
        save();
    }

    /** Offline name registration (no server auth). */
    public void offline(String name) {
        add(name, "", ProfileType.OFFLINE);
    }
}