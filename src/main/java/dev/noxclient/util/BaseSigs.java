package dev.noxclient.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BaseSigs — shared signature taxonomy (ported from nox-0.9.0-beta).
 * Classifies a block registry path or sound path into the base-tell
 * categories every finder module scores against.
 */
public final class BaseSigs {
    private static final String[][] TABLE = {
        {"chest", "barrel", "shulker_box", "ender_chest", "trapped_chest", "chiseled_bookshelf", "decorated_pot"},
        {"anvil", "enchant", "brewing", "grindstone", "smithing", "stonecutter", "loom", "cartography", "fletching", "lectern", "furnace", "blastfurnace", "smoker", "campfire", "soul_campfire"},
        {"piston", "lever", "button", "pressure_plate", "note_block", "tripwire", "comparator", "repeater", "dispenser", "dropper", "hopper", "crafter", "daylight_detector", "redstone_torch", "redstone_wire", "redstone_lamp", "observer", "target", "sculk_sensor", "sculk_shrieker", "calibrated_sculk", "copper_bulb", "tnt"},
        {"_door", "trapdoor", "fence_gate"},
        {"ender_pearl", "chorus_fruit", "enderman.teleport", "respawn_anchor", "lodestone", "portal", "end_portal", "end_gateway"},
        {"beacon", "conduit", "jukebox", "spawner", "vault", "bell", "creaking_heart"},
        {"item_frame", "glow_item_frame", "armor_stand", "painting", "leash", "minecart", "boat", "sign", "hanging_sign", "banner", "skull", "head", "flower_pot", "candle", "lantern", "chain", "glow_lichen"},
        {"player.burp", "player.hurt", "player.death", "generic.eat", "generic.drink", "experience_orb", "item.pickup", "elytra", "totem", "bow", "crossbow", "trident", "shield", "mace", "tnt.primed", "generic.explode", "wither", "lightning_bolt", "firework", "ender_eye", "end_rod", "snowball", "egg", "potion", "fishing_bobber", "bobber"},
        {"beehive", "composter", "crop", "nether_wart", "sweet_berry", "bone_meal", "villager.work", "villager.yes", "villager.no", "mooshroom", "shear", "bucket", "kelp", "pumpkin", "melon", "sugar_cane", "bamboo", "cactus", "farmland", "hay_block", "turtle_egg", "froglight", "chorus"},
        {"axe.strip", "axe.scrape", "axe.wax", "shovel.flatten", "hoe.till", "shears", "brush", "flintandsteel", "firecharge", "mace.smash"},
        {"donkey", "llama", "horse", "mule", "cat", "wolf", "parrot", "camel", "sniffer", "axolotl", "bee", "saddle", "armor_stand.place"},
    };
    private static final Cat[] ORDER = Cat.values();

    public static Cat classify(String path) {
        for (int i = 0; i < TABLE.length; i++)
            for (String needle : TABLE[i])
                if (path.contains(needle)) return ORDER[i];
        return null;
    }

    public static Cat cat(Block b) {
        if (b == null) return null;
        if (b instanceof ShulkerBoxBlock) return Cat.STORAGE;
        if (b instanceof DoorBlock) return Cat.DOOR;
        Identifier key = BuiltInRegistries.BLOCK.getKey(b);
        return key == null ? null : classify(key.getPath());
    }

    public static Cat cat(BlockState s) { return s == null ? null : cat(s.getBlock()); }

    /** Sigs that spawn naturally near villages / structures — cheap FP veto. */
    public static boolean naturallyCommon(String path) {
        return path.contains("villager") || path.contains("door") || path.contains("bell")
            || path.contains("bee") || path.contains("spawner") || path.contains("vault")
            || path.contains("decorated_pot") || path.contains("campfire") || path.contains("hay")
            || path.contains("crop") || path.contains("kelp") || path.contains("sugar_cane")
            || path.contains("cactus") || path.contains("bamboo") || path.contains("pumpkin");
    }

    /** Ambient/UI noise — never signal. */
    public static boolean boringSound(String path) {
        return path.startsWith("ui.") || path.startsWith("music.") || path.startsWith("ambient.")
            || path.startsWith("weather.") || path.startsWith("event.")
            || path.startsWith("intentionally_empty") || path.contains(".ambient")
            || path.startsWith("block.lava") || path.startsWith("block.water")
            || path.startsWith("block.bubble") || path.startsWith("entity.bat")
            || path.startsWith("entity.squid") || path.startsWith("entity.glow_squid")
            || path.startsWith("entity.tadpole") || path.startsWith("entity.tropical_fish")
            || path.startsWith("entity.cod") || path.startsWith("entity.salmon")
            || path.startsWith("entity.puffer_fish.death") || path.startsWith("block.fire.ambient")
            || path.startsWith("block.beacon.ambient") || path.startsWith("entity.vex")
            || path.startsWith("entity.phantom.ambient");
    }

    private BaseSigs() {}

    public enum Cat {
        STORAGE(0xFFFF4A90, "storage"), STATION(0xFF50D9FF, "station"),
        MECH(0xFFFFAA3C, "redstone"), DOOR(0xFFC89B6D, "door"),
        TP(0xFFB44FFF, "teleport"), INFRA(0xFF4FA8FF, "infrastructure"),
        DECOR(0xFFAAD4FF, "decoration"), PLAYER(0xFFFF6E5C, "player"),
        FARM(0xFF7CE36E, "farm"), TOOLS(0xFFFF8CE1, "tools"),
        ANIMAL(0xFFFFD08A, "animals"), LIGHT(0xFFFFFF70, "light"),
        ROOM(0xFF70E0B4, "room"), ACTIVITY(0xFF9CCCFF, "activity");
        public final int color;
        public final String label;
        Cat(int color, String label) { this.color = color; this.label = label; }
    }
}
