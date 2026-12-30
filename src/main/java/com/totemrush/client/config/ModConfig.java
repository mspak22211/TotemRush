package com.totemrush.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.totemrush.core.Difficulty;
import com.totemrush.core.GuiScales;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Saved preferences: config/totemrush.json. */
public final class ModConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("totemrush");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Serialised form. Null means "not chosen yet". */
    private static final class Data {
        Integer guiScaleLevel;
        int guiScaleOffset;
        String difficulty;
        Double missX;
        Double missY;
    }

    private final Path file;
    private final Data data;

    private ModConfig(Path file, Data data) {
        this.file = file;
        this.data = data;
    }

    public static ModConfig load(Path file) {
        Data data = null;
        if (Files.exists(file)) {
            try {
                data = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Data.class);
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        return new ModConfig(file, data == null ? new Data() : data);
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(data), StandardCharsets.UTF_8);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", file, e);
        }
    }

    /** On first use, matches Minecraft's current scale and remembers it. */
    public GuiScales.Selection guiScale(int minecraftScaleFactor) {
        Integer level = data.guiScaleLevel;
        if (level == null || level < GuiScales.MIN_LEVEL || level > GuiScales.MAX_LEVEL || data.guiScaleOffset < 0) {
            setGuiScale(GuiScales.matching(minecraftScaleFactor));
        }
        return new GuiScales.Selection(data.guiScaleLevel, data.guiScaleOffset);
    }

    public void setGuiScale(GuiScales.Selection selection) {
        data.guiScaleLevel = selection.level();
        data.guiScaleOffset = selection.offset();
        save();
    }

    public Difficulty difficulty() {
        return Difficulty.HARD.name().equals(data.difficulty) ? Difficulty.HARD : Difficulty.NORMAL;
    }

    public void setDifficulty(Difficulty difficulty) {
        data.difficulty = difficulty.name();
        save();
    }

    /** Centre of the MISS text relative to the inventory's top-left corner. */
    public double missX() {
        return data.missX == null || !Double.isFinite(data.missX) ? 88 : data.missX;
    }

    public double missY() {
        return data.missY == null || !Double.isFinite(data.missY) ? -8 : data.missY;
    }

    /** Does not save; call {@link #save()} when the drag ends. */
    public void setMissPosition(double x, double y) {
        data.missX = x;
        data.missY = y;
    }
}
