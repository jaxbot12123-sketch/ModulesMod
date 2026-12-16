package com.cherryhud.config;

import com.cherryhud.hud.HudPositionManager;
import com.cherryhud.module.Module;
import com.cherryhud.module.ModuleManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class CherryConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("cherryhud.json");

    public static class SaveData {
        public String autoTextMessage = "gg";
        public Map<String, Boolean> modules = new HashMap<>();
        public Map<String, HudPositionManager.HudPos> hudPositions = new HashMap<>();
    }

    public static void save(ModuleManager manager, HudPositionManager posManager) {
        SaveData data = new SaveData();
        for (Module m : manager.getModules()) {
            data.modules.put(m.getId(), m.isEnabled());
        }
        if (posManager != null) {
            for (Map.Entry<String, HudPositionManager.HudPos> entry : posManager.getAll().entrySet()) {
                data.hudPositions.put(
                        entry.getKey(),
                        new HudPositionManager.HudPos(entry.getValue().x, entry.getValue().y)
                );
            }
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public static void load(ModuleManager manager, HudPositionManager posManager) {
        if (!Files.exists(CONFIG_PATH)) {
            save(manager, posManager);
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Type type = new TypeToken<SaveData>() {}.getType();
            SaveData data = GSON.fromJson(reader, type);
            if (data == null) return;

            if (data.modules != null) {
                for (Module m : manager.getModules()) {
                    Boolean enabled = data.modules.get(m.getId());
                    if (enabled != null) {
                        m.setEnabled(enabled);
                    }
                }
            }
            if (posManager != null && data.hudPositions != null) {
                for (Map.Entry<String, HudPositionManager.HudPos> entry : data.hudPositions.entrySet()) {
                    if (entry.getValue() != null) {
                        posManager.setPosition(entry.getKey(), entry.getValue().x, entry.getValue().y);
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }
}
