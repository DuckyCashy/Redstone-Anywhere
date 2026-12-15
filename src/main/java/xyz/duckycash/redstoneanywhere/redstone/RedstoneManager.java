package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class RedstoneManager {
    private static final BlockFace[] FACES = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN};
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final ConnectionManager connections;
    private final PowerManager powerManager;
    private final Map<PlacementData, Integer> lastPower = new ConcurrentHashMap<>();
    private final Map<String, Integer> componentOutput = new ConcurrentHashMap<>();
    private final Map<String, PendingTransition> pending = new HashMap<>();
    private final Map<String, Deque<Long>> torchToggles = new HashMap<>();
    private final Map<String, Long> torchBurnoutUntil = new HashMap<>();
    private BukkitTask ticker;
    private long tick;
    private record PendingTransition(int target, long due) {}

    public RedstoneManager(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
        this.connections = new ConnectionManager(placements);
        this.powerManager = new PowerManager(connections, this::customPowerAt);
    }
    public void start() {
        if (ticker != null) ticker.cancel();
        long interval = Math.max(1L, plugin.getConfig().getLong("redstone.update-interval-ticks", 1L));
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, interval);
    }
    public void stop() { if (ticker != null) ticker.cancel(); ticker = null; }

    private void tick() {
        tick++;
        List<PlacementData> all = placements.getAll();
        Map<PlacementData, Integer> dust = new HashMap<>();
        for (PlacementData p : all) {
            if (!"dust".equals(p.component()) || dust.containsKey(p)) continue;
            World world = Bukkit.getWorld(p.worldId());
            if (world != null && loaded(world, virtualX(p), virtualZ(p)))
                dust.putAll(powerManager.calculateNetworkPower(world, p));
        }
        lastPower.clear();
        lastPower.putAll(dust);
        Map<String, Integer> next = new HashMap<>();
        for (PlacementData p : all) {
            World world = Bukkit.getWorld(p.worldId());
            if (world == null || !loaded(world, virtualX(p), virtualZ(p))) continue;
            int value = switch (p.component()) {
                case "dust" -> dust.getOrDefault(p, 0);
                case "torch" -> calculateTorch(world, p);
                case "repeater" -> calculateRepeater(world, p);
                case "comparator" -> calculateComparator(world, p);
                default -> 0;
            };
            next.put(p.storageKey(), clamp(value));
        }
        Map<String, Integer> previous = new HashMap<>(componentOutput);
        for (PlacementData p : all) {
            String key = p.storageKey();
            if (!next.containsKey(key)) continue;
            int old = componentOutput.getOrDefault(key, 0);
            int desired = next.get(key);
            if (p.component().equals("repeater")) desired = delayedValue(p, old, desired);
            if (p.component().equals("torch")) desired = torchTransition(p, old, desired);
            next.put(key, desired);
        }
        componentOutput.clear();
        componentOutput.putAll(next);
        if (!previous.equals(next)) notifyOutputChanges(all, previous, next);
    }

    private int calculateTorch(World world, PlacementData p) {
        Block support = world.getBlockAt(p.x(), p.y(), p.z());
        BlockFace outward = p.blockFace();
        return support.getBlockPower(outward) > 0 ? 0 : 15;
    }
    private int torchTransition(PlacementData p, int current, int desired) {
        String key = p.storageKey();
        World world = Bukkit.getWorld(p.worldId());
        if (world == null) return current;
        long now = world.getGameTime();
        if (torchBurnoutUntil.getOrDefault(key, -1L) > now) return 0;
        if (current == desired) return current;
        Deque<Long> toggles = torchToggles.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        while (!toggles.isEmpty() && now - toggles.peekFirst() > 60L) toggles.removeFirst();
        toggles.addLast(now);
        if (toggles.size() >= 8) {
            torchBurnoutUntil.put(key, now + 160L);
            toggles.clear();
            return 0;
        }
        return desired;
    }

    private int calculateRepeater(World world, PlacementData p) {
        Location component = virtualLocation(world, p);
        BlockFace front = p.facingFace();
        Location input = component.clone().subtract(front.getModX(), front.getModY(), front.getModZ());
        int inputPower = signalAt(input);
        BlockFace side = clockwise(front, opposite(p.blockFace()));
        int sidePower = Math.max(signalAt(component.clone().add(side.getModX(), side.getModY(), side.getModZ())),
            signalAt(component.clone().add(opposite(side).getModX(), opposite(side).getModY(), opposite(side).getModZ())));
        if (sidePower > 0) return componentOutput.getOrDefault(p.storageKey(), 0);
        return inputPower > 0 ? 15 : 0;
    }
    private int delayedValue(PlacementData p, int current, int desired) {
        String key = p.storageKey();
        World world = Bukkit.getWorld(p.worldId());
        if (world == null) return current;
        Location component = virtualLocation(world, p);
        BlockFace front = p.facingFace();
        int input = signalAt(component.clone().subtract(front.getModX(), front.getModY(), front.getModZ()));
        BlockFace side = clockwise(front, opposite(p.blockFace()));
        int lock = Math.max(signalAt(component.clone().add(side.getModX(), side.getModY(), side.getModZ())),
            signalAt(component.clone().add(opposite(side).getModX(), opposite(side).getModY(), opposite(side).getModZ())));
        if (lock > 0) { pending.remove(key); return current; }
        int target = input > 0 ? 15 : 0;
        if (target == current) { pending.remove(key); return current; }
        PendingTransition transition = pending.get(key);
        if (transition == null || transition.target() != target) {
            pending.put(key, new PendingTransition(target, tick + p.delay() * 2L));
            return current;
        }
        if (tick >= transition.due()) { pending.remove(key); return target; }
        return current;
    }

    private int calculateComparator(World world, PlacementData p) {
        Location component = virtualLocation(world, p);
        BlockFace front = p.facingFace();
        Location rearLocation = component.clone().subtract(front.getModX(), front.getModY(), front.getModZ());
        Block rear = rearLocation.getBlock();
        int rearPower = Math.max(signalAt(rearLocation), analogSignal(rear));
        BlockFace side = clockwise(front, opposite(p.blockFace()));
        int sidePower = Math.max(
            signalAt(component.clone().add(side.getModX(), side.getModY(), side.getModZ())),
            signalAt(component.clone().add(opposite(side).getModX(), opposite(side).getModY(), opposite(side).getModZ())));
        return p.subtractMode() ? Math.max(0, rearPower - sidePower) : (rearPower >= sidePower ? rearPower : 0);
    }
    private int analogSignal(Block block) {
        if (!(block.getState() instanceof Container container)) return block.getBlockPower();
        ItemStack[] contents = container.getInventory().getContents();
        double fullness = 0;
        int slots = 0;
        for (ItemStack stack : contents) {
            if (stack != null && !stack.getType().isAir())
                fullness += (double)stack.getAmount() / Math.max(1, stack.getMaxStackSize());
            slots++;
        }
        if (slots == 0 || fullness == 0) return 0;
        return Math.min(15, 1 + (int)Math.floor(fullness / slots * 14));
    }
    private int signalAt(Location location) {
        if (location.getWorld() == null) return 0;
        return Math.max(location.getBlock().getBlockPower(), customPowerAt(location));
    }

    public int customPowerAt(Location target) {
        if (target.getWorld() == null) return 0;
        int tx = target.getBlockX(), ty = target.getBlockY(), tz = target.getBlockZ();
        int result = 0;
        for (PlacementData p : placements.getAll()) {
            if (!p.worldId().equals(target.getWorld().getUID())) continue;
            int dx = tx - virtualX(p), dy = ty - virtualY(p), dz = tz - virtualZ(p);
            if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) continue;
            BlockFace direction = face(dx, dy, dz);
            if (direction == null) continue;
            boolean emits = switch (p.component()) {
                case "dust" -> isTangent(p.blockFace(), direction);
                case "torch" -> direction != opposite(p.blockFace());
                case "repeater", "comparator" -> direction == p.facingFace();
                default -> false;
            };
            if (emits) result = Math.max(result, componentOutput.getOrDefault(p.storageKey(), 0));
        }
        return result;
    }

    private void notifyOutputChanges(List<PlacementData> all, Map<String, Integer> oldValues,
                                     Map<String, Integer> newValues) {
        for (PlacementData p : all) {
            if (Objects.equals(oldValues.get(p.storageKey()), newValues.get(p.storageKey()))) continue;
            World world = Bukkit.getWorld(p.worldId());
            if (world == null) continue;
            for (BlockFace face : FACES) {
                Block target = world.getBlockAt(virtualX(p) + face.getModX(), virtualY(p) + face.getModY(),
                    virtualZ(p) + face.getModZ());
                if (loaded(world, target.getX(), target.getZ())) target.getState().update(true, true);
            }
        }
    }
    public void refreshSoon(World world, int x, int y, int z) {
        if (world != null) Bukkit.getScheduler().runTask(plugin, () -> updateAt(world, x, y, z));
    }
    public Map<PlacementData, Integer> update(World world, PlacementData placement) {
        Map<PlacementData, Integer> calculated = powerManager.calculateNetworkPower(world, placement);
        lastPower.putAll(calculated);
        return calculated;
    }
    public Map<PlacementData, Integer> updateAt(World world, int x, int y, int z) {
        Map<PlacementData, Integer> changed = new HashMap<>();
        for (PlacementData p : placements.getAll()) {
            if (!p.worldId().equals(world.getUID()) || !p.component().equals("dust")) continue;
            if (Math.abs(virtualX(p) - x) + Math.abs(virtualY(p) - y) + Math.abs(virtualZ(p) - z) <= 1)
                changed.putAll(update(world, p));
        }
        return Map.copyOf(changed);
    }
    public int getPower(PlacementData placement) { return lastPower.getOrDefault(placement, 0); }
    public ConnectionManager getConnections() { return connections; }
    public void forgetWorld(UUID worldId) {
        lastPower.keySet().removeIf(p -> p.worldId().equals(worldId));
        componentOutput.keySet().removeIf(k -> k.startsWith(worldId.toString() + ":"));
        pending.keySet().removeIf(k -> k.startsWith(worldId.toString() + ":"));
        torchToggles.keySet().removeIf(k -> k.startsWith(worldId.toString() + ":"));
        torchBurnoutUntil.keySet().removeIf(k -> k.startsWith(worldId.toString() + ":"));
    }
    public static int virtualX(PlacementData p) { return p.x() + p.blockFace().getModX(); }
    public static int virtualY(PlacementData p) { return p.y() + p.blockFace().getModY(); }
    public static int virtualZ(PlacementData p) { return p.z() + p.blockFace().getModZ(); }
    public static Location virtualLocation(World world, PlacementData p) {
        return new Location(world, virtualX(p), virtualY(p), virtualZ(p));
    }
    private static boolean loaded(World world, int x, int z) { return world.isChunkLoaded(x >> 4, z >> 4); }
    private static int clamp(int value) { return Math.max(0, Math.min(15, value)); }
    private static boolean isTangent(BlockFace mounted, BlockFace direction) {
        return mounted.getModX() * direction.getModX() + mounted.getModY() * direction.getModY()
            + mounted.getModZ() * direction.getModZ() == 0;
    }
    private static BlockFace clockwise(BlockFace front, BlockFace normal) {
        int x = front.getModY() * normal.getModZ() - front.getModZ() * normal.getModY();
        int y = front.getModZ() * normal.getModX() - front.getModX() * normal.getModZ();
        int z = front.getModX() * normal.getModY() - front.getModY() * normal.getModX();
        BlockFace result = face(x, y, z);
        return result == null ? BlockFace.EAST : result;
    }
    private static BlockFace opposite(BlockFace face) {
        return switch (face) {
            case NORTH -> BlockFace.SOUTH; case SOUTH -> BlockFace.NORTH;
            case EAST -> BlockFace.WEST; case WEST -> BlockFace.EAST;
            case UP -> BlockFace.DOWN; case DOWN -> BlockFace.UP;
            default -> BlockFace.SELF;
        };
    }
    private static BlockFace face(int x, int y, int z) {
        for (BlockFace f : FACES)
            if (f.getModX() == x && f.getModY() == y && f.getModZ() == z) return f;
        return null;
    }
}
