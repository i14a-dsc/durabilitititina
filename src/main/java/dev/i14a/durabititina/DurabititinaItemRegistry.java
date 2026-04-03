package dev.i14a.durabititina;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public class DurabititinaItemRegistry {

    public static final DurabititinaItemRegistry INSTANCE = new DurabititinaItemRegistry();

   
    private final Map<String, List<String>> itemsByMod = new LinkedHashMap<>();
    private boolean scanned = false;

    private DurabititinaItemRegistry() {}

    
    public void scan() {
        itemsByMod.clear();

        for (var entry : ForgeRegistries.ITEMS.getEntries()) {
            ResourceLocation key = entry.getKey().location();
            Item item = entry.getValue();

           
            ItemStack stack = new ItemStack(item);
            if (!stack.isDamageableItem()) continue;

            String modId = key.getNamespace();
            itemsByMod.computeIfAbsent(modId, k -> new ArrayList<>()).add(key.toString());
        }

       
        itemsByMod.values().forEach(list -> list.sort(ITEM_ORDER));

       
        Map<String, List<String>> sorted = new LinkedHashMap<>();
        if (itemsByMod.containsKey("minecraft")) sorted.put("minecraft", itemsByMod.get("minecraft"));
        itemsByMod.forEach((k, v) -> { if (!k.equals("minecraft")) sorted.put(k, v); });
        itemsByMod.clear();
        itemsByMod.putAll(sorted);

        scanned = true;
    }

    public boolean isScanned() { return scanned; }

    
    public Map<String, List<String>> getItemsByMod() { return Collections.unmodifiableMap(itemsByMod); }

   
   
   
   
   
   
   
    private static final List<String> SUFFIX_ORDER = List.of(
        "helmet", "chestplate", "leggings", "boots",
        "sword", "axe", "pickaxe", "shovel", "hoe",
        "shield", "elytra", "trident", "bow", "crossbow",
        "fishing_rod", "flint_and_steel", "shears"
    );

    private static int suffixPriority(String itemId) {
       
        String path = itemId.contains(":") ? itemId.substring(itemId.indexOf(':') + 1) : itemId;
        for (int i = 0; i < SUFFIX_ORDER.size(); i++) {
            if (path.endsWith(SUFFIX_ORDER.get(i))) return i;
        }
        return SUFFIX_ORDER.size();
    }

    private static String material(String itemId) {
        String path = itemId.contains(":") ? itemId.substring(itemId.indexOf(':') + 1) : itemId;
        for (String suffix : SUFFIX_ORDER) {
            if (path.endsWith("_" + suffix)) {
                return path.substring(0, path.length() - suffix.length() - 1);
            }
            if (path.equals(suffix)) return "";
        }
        return path;
    }

    private static final Comparator<String> ITEM_ORDER = Comparator
       
        .comparing(DurabititinaItemRegistry::material)
       
        .thenComparingInt(DurabititinaItemRegistry::suffixPriority)
       
        .thenComparing(Comparator.naturalOrder());
}
