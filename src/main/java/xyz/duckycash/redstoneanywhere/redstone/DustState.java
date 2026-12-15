package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.block.BlockFace;

import java.util.EnumMap;
import java.util.Map;

/** Immutable set of connection states for all six possible mounting faces. */
public final class DustState {
    private final Map<BlockFace, FaceState> faces;

    public DustState() {
        this.faces = new EnumMap<>(BlockFace.class);
    }

    private DustState(Map<BlockFace, FaceState> faces) {
        this.faces = new EnumMap<>(faces);
    }

    public FaceState face(BlockFace face) {
        return faces.get(face);
    }

    public boolean hasFace(BlockFace face) {
        return faces.containsKey(face);
    }

    public DustState withFace(BlockFace face, FaceState state) {
        Map<BlockFace, FaceState> next = new EnumMap<>(faces);
        next.put(face, state);
        return new DustState(next);
    }

    public DustState withoutFace(BlockFace face) {
        Map<BlockFace, FaceState> next = new EnumMap<>(faces);
        next.remove(face);
        return new DustState(next);
    }

    public int faceCount() {
        return faces.size();
    }

    public Map<BlockFace, FaceState> faces() {
        return Map.copyOf(faces);
    }
}
