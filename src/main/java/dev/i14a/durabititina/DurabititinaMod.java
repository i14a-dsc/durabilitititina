package dev.i14a.durabititina;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(DurabititinaMod.MODID)
public class DurabititinaMod {

  public static final String MODID = "durabititina";
  private static final Logger LOGGER = LogUtils.getLogger();

  public DurabititinaMod(IEventBus modEventBus, ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.COMMON, DurabititinaConfig.SPEC, "durabititina-common.toml");

    modEventBus.addListener(this::onCommonSetup);
    modEventBus.addListener(this::onLoadComplete);

    NeoForge.EVENT_BUS.register(InfiniteDurabilityHandler.class);
    LOGGER.info("Durabititina mod loaded.");
  }

  private void onCommonSetup(FMLCommonSetupEvent event) {
    LOGGER.info("Durabititina: Common setup initialized.");
  }

  private void onLoadComplete(FMLLoadCompleteEvent event) {
    event.enqueueWork(() -> {
      DurabititinaItemRegistry.INSTANCE.scan();
      LOGGER.info("Durabititina: scanned damageable items.");
    });
  }
}
