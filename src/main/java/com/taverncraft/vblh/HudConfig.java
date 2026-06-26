package com.taverncraft.vblh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static HudConfig INSTANCE = new HudConfig();

    public int hotbarX = 8;
    public int bottomMargin = 8;
    public int slotSize = 22;
    public int slotStep = 22;
    public int itemInset = 3;
    public int xpGap = 8;
    public int xpWidth = 6;
    public int xpLevelYOffset = -12;
    public boolean showOffhandSlot = true;
    public boolean showSelectedItemName = false;
    public int slotFillColor = 0x66000000;
    public int slotBorderColor = 0xFF777777;
    public int slotSelectedBorderColor = 0xFFE6F4D8;
    public int xpBackgroundColor = 0xAA102018;
    public int xpBorderColor = 0xFF254E49;
    public int xpFillColor = 0xFF5FFF2F;
    public int xpLevelColor = 0xFF80FF20;

    public static HudConfig get() {
        return INSTANCE;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("vertical_bottom_left_hud.json");
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                HudConfig loaded = GSON.fromJson(reader, HudConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (Exception ignored) {
                INSTANCE = new HudConfig();
            }
        }
        save();
    }

    public static void save() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("vertical_bottom_left_hud.json");
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException ignored) {
        }
    }
}
