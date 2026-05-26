package dev.i14a.durabititina;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = DurabititinaMod.MODID, dist = Dist.CLIENT)
public class DurabititinaClientMod {

  public DurabititinaClientMod(ModContainer container) {
    container.registerExtensionPoint(IConfigScreenFactory.class, (mc, parent) -> new DurabititinaConfigScreen(parent));
  }
}
