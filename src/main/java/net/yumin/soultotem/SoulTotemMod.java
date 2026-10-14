package net.yumin.soultotem;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod("soultotem")
public class SoulTotemMod {
    public static final String MODID = "soultotem";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SoulTotemMod(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_MODE_TABS.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        modContainer.registerConfig(Type.COMMON, Config.SPEC);
        DeathEventHandler.register(NeoForge.EVENT_BUS);
    }
}
