package dev.i14a.durabititina;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = DurabititinaMod.MODID)
public class InfiniteDurabilityHandler {

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post event) {
    Player player = event.getEntity();
    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
      applyInfinite(player.getInventory().getItem(i));
    }
  }

  @SubscribeEvent
  public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
    applyInfinite(event.getItemEntity().getItem());
  }

  private static void applyInfinite(ItemStack stack) {
    if (stack.isEmpty() || !stack.isDamageableItem()) return;

    Item item = stack.getItem();
    ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
    if (key == null) return;

    boolean enabled = DurabititinaConfig.INSTANCE.isEnabled(key.toString());

    if (enabled) {
      stack.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
    } else {
      stack.remove(DataComponents.UNBREAKABLE);
    }
  }
}
