package dev.i14a.durabititina;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DurabititinaMod.MODID)
public class InfiniteDurabilityHandler {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            applyInfinite(player.getInventory().getItem(i));
        }
    }

    @SubscribeEvent
    public static void onItemPickup(PlayerEvent.ItemPickupEvent event) {
        applyInfinite(event.getStack());
    }

    private static void applyInfinite(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return;

        Item item = stack.getItem();
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        if (key == null) return;

        boolean enabled = DurabititinaConfig.INSTANCE.isEnabled(key.toString());

        if (enabled) {
            stack.getOrCreateTag().putBoolean("Unbreakable", true);
            int flags = stack.getOrCreateTag().getInt("HideFlags");
            stack.getOrCreateTag().putInt("HideFlags", flags | 4);
        } else {
            var tag = stack.getTag();
            if (tag != null && tag.contains("Unbreakable")) {
                tag.remove("Unbreakable");
            }
        }
    }
}
