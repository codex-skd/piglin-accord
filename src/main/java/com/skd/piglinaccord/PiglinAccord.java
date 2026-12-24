package com.skd.piglinaccord;

import com.mojang.logging.LogUtils;
import com.skd.piglinaccord.registry.ModAttachments;
import com.skd.piglinaccord.registry.ModMemoryModuleTypes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(PiglinAccord.MOD_ID)
public class PiglinAccord {
    public static final String MOD_ID = "piglin_accord";
    private static final Logger LOGGER = LogUtils.getLogger();

    public PiglinAccord(IEventBus modBus, ModContainer container) {
        ModAttachments.ATTACHMENT_TYPES.register(modBus);
        ModMemoryModuleTypes.MEMORY_MODULE_TYPES.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, PiglinAccordConfig.COMMON_SPEC);
        LOGGER.info("Piglin Accord loaded");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
