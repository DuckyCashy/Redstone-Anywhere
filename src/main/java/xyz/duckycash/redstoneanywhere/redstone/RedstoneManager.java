package xyz.duckycash.redstoneanywhere.redstone;

import org.bukkit.Bukkit;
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
    private static final BlockFace[] CARDINAL = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
        BlockFace.WEST, BlockFace.UP, BlockFace.DOWN};
    private final RedStoneAnywhere plugin;
    private final PlacementManager placements;
    private final ConnectionManager connections;
    private final PowerManager powerManager;
    private final Map<PlacementData, Integer> lastPower = new ConcurrentHashMap<>();
    private final Map<String, Integer> componentOutput = new ConcurrentHashMap<>();
    private final Map<String, Long> repeaterDue = new ConcurrentHashMap<>();
    private BukkitTask ticker;
    private long tick;

    public RedstoneManager(RedStoneAnywhere plugin, PlacementManager placements) {
        this.plugin = plugin;
        this.placements = placements;
        this.connections = new ConnectionManager(placements);
        this.powerManager = new PowerManager(placements, connections, this::customPowerAt);
    }

    public void start() {
        if (ticker != null) ticker.cancel();
        long interval = Math.max(1L, plugin.getConfig().getLong("redstone.update-interval-ticks", 1L));
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, interval);
    }

    public void stop() {
        if (ticker != null) ticker.cancel();
        ticker = null;
    }

    private void tick() {
        tick++;
        List<PlacementData> all = placements.getAll();
        Map<PlacementData, Integer> dust = new HashMap<>();
        for (PlacementData p : all) {
            if (!p.component().equals("dust") || dust.containsKey(p)) continue;
            World world = Bukkit.getWorld(p.worldId());
            if (world != null && world.isChunkLoaded(p.x() >> 4, p.z() >> 4))
                dust.putAll(powerManager.calculateNetworkPower(world, p));
        }
        lastPower.clear();
        lastPower.putAll(dust);

        Map<String, Integer> next = new HashMap<>();
        for (PlacementData p : all) {
            World world = Bukkit.getWorld(p.worldId());
            if (world == null || !world.isChunkLoaded(p.x() >> 4, p.z() >> 4)) continue;
            Block support = world.getBlockAt(p.x(), p.y(), p.z());
            int power = switch (p.component()) {
                case "dust" -> dust.getOrDefault(p, 0);
                case "torch" -> torchPower(support);
                case "repeater" -> repeaterPower(support, p);
                case "comparator" -> comparatorPower(support, p);
                default -> 0;
            };
            next.put(p.storageKey(), Math.max(0, Math.min(15, power)));
        }
        Map<String, Integer> previous = new HashMap<>(componentOutput);
        componentOutput.clear();
        componentOutput.putAll(next);
        if (!previous.equals(next)) notifyOutputChanges(all, previous, next);
    }

    private int torchPower(Block support) {
        return strongestVanillaPower(support) > 0 ? 0 : 15;
    }

    private int repeaterPower(Block support, PlacementData p) {
        Block input = support.getRelative(opposite(p.facingFace()));
        int incoming = Math.max(input.getBlockPower(), customPowerAt(input.getLocation()));
        String key = p.storageKey();
        int current = componentOutput.getOrDefault(key, 0);
        if (incoming > 0) {
            if (current == 0 && !repeaterDue.containsKey(key))
                repeaterDue.put(key, tick + p.delay() * 2L);
            if (repeaterDue.getOrDefault(key, Long.MAX_VALUE) <= tick) {
                repeaterDue.remove(key);
                return 15;
            }
            return current;
        }
        repeaterDue.remove(key);
        return 0;
    }

    private int comparatorPower(Block support, PlacementData p) {
        Block rearBlock = support.getRelative(opposite(p.facingFace()));
        int rear = Math.max(rearBlock.getBlockPower(), containerSignal(rearBlock));
        BlockFace sideFace = p.facingFace().getModX() != 0 ? BlockFace.NORTH : BlockFace.EAST;
        BlockFace otherSide = opposite(sideFace);
        int side = Math.max(support.getRelative(sideFace).getBlockPower(),
            support.getRelative(otherSide).getBlockPower());
        side = Math.max(side, Math.max(customPowerAt(support.getRelative(sideFace).getLocation()),
            customPowerAt(support.getRelative(otherSide).getLocation())));
        return p.subtractMode() ? Math.max(0, rear - side) : (rear >= side ? rear : 0);
    }

    private int containerSignal(Block block) {
        if (!(block.getState() instanceof Container container)) return 0;
        ItemStack[] contents = container.getInventory().getContents();
        double fullness = 0;
        int slots = 0;
        for (ItemStack stack : contents) {
            if (stack != null && !stack.getType().isAir())
                fullness += (double) stack.getAmount() / Math.max(1, stack.getMaxStackSize());
            slots++;
        }
        if (slots == 0 || fullness == 0) return 0;
        return Math.min(15, 1 + (int) Math.floor((fullness / slots) * 14));
    }

    private int strongestVanillaPower(Block block) {
        int power = block.getBlockPower();
        for (BlockFace face : CARDINAL) power = Math.max(power, block.getRelative(face).getBlockPower());
        return power;
    }

    public int customPowerAt(org.bukkit.Location location) {
        if (location.getWorld() == null) return 0;
        int x = location.getBlockX(), y = location.getBlockY(), z = location.getBlockZ();
        int result = 0;
        for (PlacementData p : placements.getAll()) {
            if (!p.worldId().equals(location.getWorld().getUID())) continue;
            int dx = x - p.x(), dy = y - p.y(), dz = z - p.z();
            if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) continue;
            BlockFace direction = face(dx, dy, dz);
            if (direction == null) continue;
            boolean emits = switch (p.component()) {
                case "dust" -> isTangent(p.blockFace(), direction);
                case "torch" -> direction != p.blockFace();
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
            for (BlockFace face : CARDINAL) {
                Block target = world.getBlockAt(p.x() + face.getModX(), p.y() + face.getModY(), p.z() + face.getModZ());
                if (world.isChunkLoaded(target.getX() >> 4, target.getZ() >> 4))
                    target.getState().update(true, true);
            }
        }
    }

    public void refreshSoon(World world, int x, int y, int z) {
        if (world == null) return;
        Bukkit.getScheduler().runTask(plugin, () -> updateAt(world, x, y, z));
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
            if (Math.abs(p.x() - x) + Math.abs(p.y() - y) + Math.abs(p.z() - z) <= 1)
                changed.putAll(update(world, p));
        }
        return Map.copyOf(changed);
    }

    public int getPower(PlacementData placement) { return lastPower.getOrDefault(placement, 0); }
    public ConnectionManager getConnections() { return connections; }
    public void forgetWorld(UUID worldId) {
        lastPower.keySet().removeIf(p -> p.worldId().equals(worldId));
        componentOutput.keySet().removeIf(k -> k.startsWith(worldId.toString() + ":"));
    }

    private static boolean isTangent(BlockFace mounted, BlockFace direction) {
        return mounted.getModX() * direction.getModX()
            + mounted.getModY() * direction.getModY()
            + mounted.getModZ() * direction.getModZ() == 0;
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
        for (BlockFace f : CARDINAL)
            if (f.getModX() == x && f.getModY() == y && f.getModZ() == z) return f;
        return null;
    }
}
