package xyz.duckycash.redstoneanywhere.persistence;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class PlacementStorage {
    private final RedStoneAnywhere plugin;
    private final File file;
    private final List<PlacementData> placements = new ArrayList<>();

    public PlacementStorage(RedStoneAnywhere plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "placements.yml");
    }

    public void load() {
        placements.clear();
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("placements");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            String base = "placements." + key + ".";
            try {
                String world = yaml.getString(base + "world");
                if (world == null) throw new IllegalArgumentException("Missing world UUID");
                placements.add(new PlacementData(UUID.fromString(world),
                    yaml.getInt(base + "x"), yaml.getInt(base + "y"), yaml.getInt(base + "z"),
                    yaml.getString(base + "component", "dust"),
                    yaml.getString(base + "face", "UP"),
                    yaml.getString(base + "facing", "NORTH"),
                    Math.max(1, Math.min(4, yaml.getInt(base + "delay", 1))),
                    yaml.getBoolean(base + "subtract-mode", false)));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Skipping invalid placement record: " + key);
            }
        }
        plugin.getLogger().info("Loaded " + placements.size() + " component placements.");
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (PlacementData p : placements) {
            String base = "placements." + p.storageKey().replace(':', '_') + ".";
            yaml.set(base + "world", p.worldId().toString());
            yaml.set(base + "x", p.x()); yaml.set(base + "y", p.y()); yaml.set(base + "z", p.z());
            yaml.set(base + "component", p.component()); yaml.set(base + "face", p.blockFace().name());
            yaml.set(base + "facing", p.facingFace().name()); yaml.set(base + "delay", p.delay());
            yaml.set(base + "subtract-mode", p.subtractMode());
        }
        try {
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs())
                throw new IOException("Could not create plugin data directory.");
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save placement data: " + exception.getMessage());
        }
    }

    public List<PlacementData> getPlacements() { return placements; }
}
