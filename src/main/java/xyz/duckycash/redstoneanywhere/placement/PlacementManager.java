package xyz.duckycash.redstoneanywhere.placement;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.persistence.PlacementStorage;
import java.util.List;
import java.util.UUID;

public final class PlacementManager {
    private final RedStoneAnywhere plugin;
    private final PlacementStorage storage;

    public PlacementManager(RedStoneAnywhere plugin, PlacementStorage storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public void register(Location location, String component) {
        register(location, component, BlockFace.UP, BlockFace.NORTH);
    }

    public void register(Location location, String component, BlockFace face) {
        register(location, component, face, BlockFace.NORTH);
    }

    public void register(Location location, String component, BlockFace face, BlockFace facing) {
        if (location.getWorld() == null) return;
        removeAt(location, face);
        storage.getPlacements().add(new PlacementData(location.getWorld().getUID(),
            location.getBlockX(), location.getBlockY(), location.getBlockZ(),
            component, face.name(), facing.name(), 1, false));
        saveIfEnabled();
    }

    public boolean update(PlacementData updated) {
        for (int i = 0; i < storage.getPlacements().size(); i++) {
            if (storage.getPlacements().get(i).storageKey().equals(updated.storageKey())) {
                storage.getPlacements().set(i, updated);
                saveIfEnabled();
                return true;
            }
        }
        return false;
    }

    public boolean removeAt(Location location) {
        if (location.getWorld() == null) return false;
        UUID worldId = location.getWorld().getUID();
        boolean removed = storage.getPlacements().removeIf(data ->
            data.worldId().equals(worldId) && data.x() == location.getBlockX()
                && data.y() == location.getBlockY() && data.z() == location.getBlockZ());
        if (removed) saveIfEnabled();
        return removed;
    }

    public boolean removeAt(Location location, BlockFace face) {
        if (location.getWorld() == null) return false;
        UUID worldId = location.getWorld().getUID();
        boolean removed = storage.getPlacements().removeIf(data ->
            data.worldId().equals(worldId) && data.x() == location.getBlockX()
                && data.y() == location.getBlockY() && data.z() == location.getBlockZ()
                && data.blockFace() == face);
        if (removed) saveIfEnabled();
        return removed;
    }

    public PlacementData getAt(World world, int x, int y, int z, BlockFace face) {
        if (world == null) return null;
        UUID id = world.getUID();
        return storage.getPlacements().stream().filter(data -> data.worldId().equals(id)
            && data.x() == x && data.y() == y && data.z() == z && data.blockFace() == face)
            .findFirst().orElse(null);
    }

    public List<PlacementData> getAll() {
        return List.copyOf(storage.getPlacements());
    }

    private void saveIfEnabled() {
        if (plugin.getConfig().getBoolean("settings.autosave", true)) storage.save();
    }
}
