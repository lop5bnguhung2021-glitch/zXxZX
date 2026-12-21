package io.github.litemaprint.config;

import io.github.litemaprint.AutoPrinterMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PrinterConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(AutoPrinterMod.MOD_ID + ".json");

    public boolean enabled = true;
    public double range = 5.0;
    public boolean requireSneak = true;
    public boolean autoAlign = true;
    public boolean autoSwitch = true;
    public boolean strictFacing = true;
    public PlacementProtocolMode placementProtocol = PlacementProtocolMode.CARPET_ACCURATE;
    public int delayTicks = 2;
    public int blocksPerTick = 1;
    public boolean ignoreFluids = true;
    public boolean supportOnly = false;
    public boolean renderTargetBox = true;
    public boolean showHudStatus = true;
    public List<String> blacklist = new ArrayList<>(Arrays.asList("minecraft:tnt", "minecraft:lava_bucket", "minecraft:bedrock"));

    public static PrinterConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                PrinterConfig loaded = GSON.fromJson(json, PrinterConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    return loaded;
                }
            } catch (IOException e) {
                AutoPrinterMod.LOGGER.warn("Failed to read config, using defaults", e);
            }
        }
        PrinterConfig defaults = new PrinterConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        clamp();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            AutoPrinterMod.LOGGER.warn("Failed to write config", e);
        }
    }

    public void clamp() {
        this.range = Math.max(1.0, Math.min(6.0, this.range));
        this.delayTicks = Math.max(0, Math.min(20, this.delayTicks));
        this.blocksPerTick = Math.max(1, Math.min(4, this.blocksPerTick));
        if (this.placementProtocol == null) {
            this.placementProtocol = PlacementProtocolMode.CARPET_ACCURATE;
        }
        if (this.blacklist == null) {
            this.blacklist = new ArrayList<>();
        }
    }
}
