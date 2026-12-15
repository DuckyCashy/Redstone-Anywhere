package xyz.duckycash.redstoneanywhere.persistence;

import xyz.duckycash.redstoneanywhere.placement.PlacementData;

import java.util.List;

/** Small persistence facade kept separate from placement logic. */
public final class DataManager {
    private final PlacementStorage storage;

    public DataManager(PlacementStorage storage) {
        this.storage = storage;
    }

    public void load() {
        storage.load();
    }

    public void save() {
        storage.save();
    }

    public List<PlacementData> placements() {
        return List.copyOf(storage.getPlacements());
    }
}
