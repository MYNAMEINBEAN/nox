package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Interact;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Corz AutoBuilder core: real .litematic parsing, material analysis, preview and assisted placement. */
public class SchematicBuilder extends Module {
    public static final Map<BlockPos, Integer> MARKS = new ConcurrentHashMap<>();
    public static final Map<BlockPos, String> LABELS = new ConcurrentHashMap<>();
    private final Setting.Str file = add(new Setting.Str("Schematic", "build.litematic"));
    private final Setting.Num radius = add(new Setting.Num("Build radius", 5, 2, 12));
    private final Setting.Num blocksPerMinute = add(new Setting.Num("Blocks per minute", 80, 5, 240));
    private final Setting.Bool preview = add(new Setting.Bool("Preview marks", true));
    private final Setting.Bool correctOnly = add(new Setting.Bool("Only missing blocks", true));
    private final Setting.Bool chatLog = add(new Setting.Bool("Chat log", true));
    private final ArrayList<Part> parts = new ArrayList<>();
    private final Map<Block, Integer> materials = new HashMap<>();
    private final Set<BlockPos> skipped = new HashSet<>();
    private BlockPos origin; private volatile boolean loading; private String loadError = "not loaded";
    private Part active; private int delay, attempts;
    private final java.util.Random rnd = new java.util.Random();

    private record Part(BlockPos pos, BlockState state) {}

    public SchematicBuilder() { super("SchematicBuilder", "Litematic preview and assisted placement", Category.DONUTSMP); risky = true; }

    @Override protected void onEnable() {
        MARKS.clear(); LABELS.clear(); skipped.clear(); active = null; attempts = 0;
        origin = mc.player != null ? mc.player.blockPosition().immutable() : null;
        loadAsync();
    }
    @Override protected void onDisable() { MARKS.clear(); LABELS.clear(); active = null; }

    private void loadAsync() {
        loading = true; loadError = "loading";
        new Thread(() -> {
            try {
                parts.clear(); materials.clear();
                Path p = locate(file.get());
                parseLitematic(p);
                loadError = parts.isEmpty() ? "empty schematic" : "loaded";
                say("loaded " + parts.size() + " blocks from " + p.getFileName());
            } catch (Throwable t) {
                parts.clear(); materials.clear();
                loadError = String.valueOf(t.getMessage());
                say("schematic load failed: " + loadError);
            } finally { loading = false; }
        }, "nox-schematic-load").start();
    }
    private Path locate(String name) throws java.io.IOException {
        String clean = name == null || name.isBlank() ? "build.litematic" : name.trim();
        Path game = mc.gameDirectory.toPath();
        Path[] candidates = {
            game.resolve("schematics").resolve(clean),
            game.resolve("nox/schematics").resolve(clean),
            game.resolve(clean),
            Path.of(clean)
        };
        for (Path p : candidates) if (Files.isRegularFile(p)) return p;
        throw new java.io.IOException("file not found in schematics/, nox/schematics/ or game dir");
    }
    private void parseLitematic(Path path) throws Exception {
        CompoundTag root = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
        CompoundTag regions = root.getCompoundOrEmpty("Regions");
        int count = 0;
        for (String rn : regions.keySet()) {
            CompoundTag region = regions.getCompoundOrEmpty(rn);
            CompoundTag sizeTag = region.getCompoundOrEmpty("Size");
            CompoundPos size = pos(sizeTag);
            CompoundPos pos = pos(region.getCompoundOrEmpty("Position"));
            int sx = Math.abs(size.x), sy = Math.abs(size.y), sz = Math.abs(size.z);
            if (sx <= 0 || sy <= 0 || sz <= 0) continue;
            ListTag paletteTag = region.getListOrEmpty("Palette");
            ArrayList<BlockState> palette = new ArrayList<>();
            for (int i = 0; i < paletteTag.size(); i++) palette.add(parseState(paletteTag.getCompoundOrEmpty(i)));
            long[] data = region.getLongArray("BlockStates").orElse(new long[0]);
            if (palette.isEmpty() || data.length == 0) continue;
            int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(Math.max(1, palette.size() - 1)));
            long mask = (1L << bits) - 1;
            for (int y = 0; y < sy; y++) for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) {
                int idx = x + z * sx + y * sx * sz;
                long bit = (long) idx * bits;
                int word = (int)(bit >>> 6);
                int off = (int)(bit & 63);
                if (word >= data.length) continue;
                long packed = data[word] >>> off;
                if (off + bits > 64 && word + 1 < data.length)
                    packed |= data[word + 1] << (64 - off);
                int pi = (int)(packed & mask);
                if (pi < 0 || pi >= palette.size()) continue;
                BlockState st = palette.get(pi);
                if (st == null || st.isAir()) continue;
                BlockPos world = origin.offset(pos.x + x, pos.y + y, pos.z + z);
                parts.add(new Part(world, st));
                materials.merge(st.getBlock(), 1, Integer::sum);
                if (++count >= 250_000) throw new IllegalStateException("schematic too large (250k block safety cap)");
            }
        }
    }
    private record CompoundPos(int x, int y, int z) {}
    private CompoundPos pos(CompoundTag t) {
        return new CompoundPos(t.getIntOr("x", t.getIntOr("X", 0)), t.getIntOr("y", t.getIntOr("Y", 0)), t.getIntOr("z", t.getIntOr("Z", 0)));
    }
    private BlockState parseState(CompoundTag tag) {
        String name = tag.getStringOr("Name", "minecraft:air");
        if (!name.contains(":")) name = "minecraft:" + name;
        Block b = BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(name));
        if (b == null) return Blocks.AIR.defaultBlockState();
        BlockState st = b.defaultBlockState();
        CompoundTag props = tag.getCompoundOrEmpty("Properties");
        for (String key : props.keySet()) {
            Property<?> prop = b.getStateDefinition().getProperty(key);
            if (prop == null) continue;
            st = applyProperty(st, prop, props.getStringOr(key, ""));
        }
        return st;
    }
    private static <T extends Comparable<T>> BlockState applyProperty(BlockState st, Property<T> prop, String value) {
        return prop.getValue(value).map(v -> st.setValue(prop, v)).orElse(st);
    }

    @Override public void onTick() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (loading || parts.isEmpty()) return;
        if (dev.noxclient.util.StaffGuard.quiet()) return;
        refreshPreview();
        if (delay-- > 0) return;
        Part target = active != null ? active : nextTarget();
        if (target == null) { active = null; delay = 20; return; }
        if (!target.equals(active)) { active = target; attempts = 0; }
        if (!Interact.inReach(target.pos)) {
            skipped.add(target.pos); active = null; delay = 3; return;
        }
        BlockState current = mc.level.getBlockState(target.pos);
        if (current.equals(target.state)) { parts.remove(target); active = null; attempts = 0; delay = 1; return; }
        int slot = findBlockItem(target.state.getBlock());
        if (slot < 0) {
            loadError = "missing " + id(target.state.getBlock());
            delay = 25; return;
        }
        var inv = mc.player.getInventory();
        if (inv.getSelectedSlot() != slot) {
            inv.setSelectedSlot(slot);
            mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(slot));
            delay = 2 + rnd.nextInt(3); return;
        }
        Direction face = supportFace(target.pos);
        if (face == null) {
            if (++attempts > 3) { skipped.add(target.pos); active = null; attempts = 0; }
            delay = 5; return;
        }
        if (!Interact.aimReady()) {
            Interact.placeOn(target.pos.relative(face.getOpposite()), face);
            delay = 2; return;
        }
        var hit = Interact.placeOn(target.pos.relative(face.getOpposite()), face);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mark("placed schematic block");
        attempts++;
        double ms = 60000.0 / Math.max(5, blocksPerMinute.get());
        delay = Math.max(1, (int)Math.round(ms / 50.0 * (0.75 + rnd.nextDouble() * .5)));
        if (attempts > 8) { skipped.add(target.pos); active = null; attempts = 0; }
    }
    private Part nextTarget() {
        double r2 = radius.get() * radius.get();
        return parts.stream()
            .filter(p -> !skipped.contains(p.pos))
            .filter(p -> p.pos.distSqr(mc.player.blockPosition()) <= r2)
            .filter(p -> !correctOnly.on() || mc.level.getBlockState(p.pos).isAir() || !mc.level.getBlockState(p.pos).equals(p.state))
            .filter(p -> !mc.level.getBlockState(p.pos).equals(p.state))
            .min(Comparator.comparingInt((Part p) -> p.pos.getY()).thenComparingDouble(p -> p.pos.distSqr(mc.player.blockPosition())))
            .orElse(null);
    }
    private Direction supportFace(BlockPos target) {
        Direction[] order = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};
        for (Direction face : order) {
            BlockPos support = target.relative(face.getOpposite());
            if (support.equals(mc.player.blockPosition()) || support.equals(mc.player.blockPosition().above())) continue;
            var st = mc.level.getBlockState(support);
            if (!st.isAir() && !st.canBeReplaced()) return face;
        }
        return null;
    }
    private int findBlockItem(Block block) {
        for (int i = 0; i < 9; i++) {
            var st = mc.player.getInventory().getItem(i);
            if (st.getItem() instanceof BlockItem bi && bi.getBlock() == block) return i;
        }
        return -1;
    }
    private void refreshPreview() {
        if (!preview.on()) { MARKS.clear(); LABELS.clear(); return; }
        MARKS.clear(); LABELS.clear();
        double r2 = Math.max(8, radius.get() * 16) * Math.max(8, radius.get() * 16);
        int n = 0;
        for (Part p : parts) {
            if (p.pos.distSqr(mc.player.blockPosition()) > r2) continue;
            boolean ok = mc.level.getBlockState(p.pos).equals(p.state);
            MARKS.put(p.pos, ok ? 0x6655FF88 : 0xAAFFAA00);
            if (!ok && n++ < 12) LABELS.put(p.pos, id(p.state.getBlock()));
            if (n > 80) break;
        }
    }
    private String id(Block b) {
        String s = BuiltInRegistries.BLOCK.getKey(b).toString();
        return s.substring(s.indexOf(':') + 1);
    }
    private void say(String s) {
        if (chatLog.on() && mc.player != null) mc.player.sendSystemMessage(Component.literal("§7[NOX] builder: " + s));
    }
    @Override public String status() {
        if (loading) return "loading schematic";
        if (!parts.isEmpty()) return parts.size() + " blocks left, " + materials.size() + " materials";
        return loadError;
    }
}
