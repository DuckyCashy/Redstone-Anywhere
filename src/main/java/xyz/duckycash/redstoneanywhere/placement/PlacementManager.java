package xyz.duckycash.redstoneanywhere.placement;

import org.bukkit.Location;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.persistence.PlacementStorage;

import java.util.UUID;

public final class PlacementManager {
    private final RedStoneAnywhere plugin;
    private final PlacementStorage storage;

    public PlacementManager(RedStoneAnywhere plugin, PlacementStorage storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void register(Location location, String component) {
        if (location.getWorld() == null) return;
        removeAt(location);
        storage.getPlacements().add(new PlacementData(
            location.getWorld().getUID(),
            location.getBlockX(), location.getBlockY(), location.getBlockZ(), component
        ));
        saveIfEnabled();
    }

    public boolean removeAt(Location location) {
        if (location.getWorld() == null) return false;
        UUID worldId = location.getWorld().getUID();
        boolean removed = storage.getPlacements().removeIf(data ->
            data.worldId().equals(worldId)
                && data.x() == location.getBlockX()
                && data.y() == location.getBlockY()
                && data.z() == location.getBlockZ()
        );
        if (removed) saveIfEnabled();
        return removed;
    }

    private void saveIfEnabled() {
        if (plugin.getConfig().getBoolean("settings.autosave", true)) storage.save();
    }
}
