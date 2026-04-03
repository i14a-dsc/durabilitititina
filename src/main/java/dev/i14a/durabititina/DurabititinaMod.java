package dev.i14a.durabititina;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DurabititinaMod.MODID)
public class DurabititinaMod {
    public static final String MODID = "durabititina";
    private static final Logger LOGGER = LogUtils.getLogger();

    public DurabititinaMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DurabititinaConfig.SPEC, "durabititina-common.toml");

        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::onLoadComplete);
        bus.addListener(this::onClientSetup);

        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("Durabititina mod loaded.");
    }

    
    private void onLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            DurabititinaItemRegistry.INSTANCE.scan();
            LOGGER.info("Durabititina: scanned damageable items.");
        });
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        ModLoadingContext.get().registerExtensionPoint(
            net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory(
                (mc, parent) -> new DurabititinaConfigScreen(parent)
            )
        );
    }
}
