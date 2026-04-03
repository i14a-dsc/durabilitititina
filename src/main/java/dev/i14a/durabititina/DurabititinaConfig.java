package dev.i14a.durabititina;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

public class DurabititinaConfig {

    public static final ForgeConfigSpec SPEC;
    public static final DurabititinaConfig INSTANCE;

    private static final List<String> DEFAULT_ENABLED = List.of(
        "minecraft:leather_helmet", "minecraft:leather_chestplate",
        "minecraft:leather_leggings", "minecraft:leather_boots",
        "minecraft:wooden_sword", "minecraft:wooden_pickaxe", "minecraft:wooden_axe",
        "minecraft:wooden_shovel", "minecraft:wooden_hoe",
        "minecraft:chainmail_helmet", "minecraft:chainmail_chestplate",
        "minecraft:chainmail_leggings", "minecraft:chainmail_boots",
        "minecraft:stone_sword", "minecraft:stone_pickaxe", "minecraft:stone_axe",
        "minecraft:stone_shovel", "minecraft:stone_hoe",
        "minecraft:iron_sword", "minecraft:iron_pickaxe", "minecraft:iron_axe",
        "minecraft:iron_shovel", "minecraft:iron_hoe",
        "minecraft:iron_helmet", "minecraft:iron_chestplate",
        "minecraft:iron_leggings", "minecraft:iron_boots",
        "minecraft:golden_sword", "minecraft:golden_pickaxe", "minecraft:golden_axe",
        "minecraft:golden_shovel", "minecraft:golden_hoe",
        "minecraft:golden_helmet", "minecraft:golden_chestplate",
        "minecraft:golden_leggings", "minecraft:golden_boots"
    );

    static {
        Pair<DurabititinaConfig, ForgeConfigSpec> specPair =
            new ForgeConfigSpec.Builder().configure(DurabititinaConfig::new);
        SPEC = specPair.getRight();
        INSTANCE = specPair.getLeft();
    }

    public final ForgeConfigSpec.ConfigValue<List<? extends String>> enabledItems;

    public DurabititinaConfig(ForgeConfigSpec.Builder builder) {
        enabledItems = builder
            .comment("List of item registry names that have infinite durability.")
            .defineListAllowEmpty(
                List.of("enabled_items"),
                () -> new ArrayList<>(DEFAULT_ENABLED),
                o -> o instanceof String
            );
    }

    public boolean isEnabled(String registryName) {
        return enabledItems.get().contains(registryName);
    }

    public void setEnabled(String registryName, boolean enabled) {
        List<String> current = new ArrayList<>(enabledItems.get());
        if (enabled) {
            if (!current.contains(registryName)) current.add(registryName);
        } else {
            current.remove(registryName);
        }
        enabledItems.set(current);
    }
}
