package com.kuronami.pinboard_anytime;

import com.kuronami.pinboard_anytime.registry.PABlockEntities;
import com.kuronami.pinboard_anytime.registry.PABlocks;
import com.kuronami.pinboard_anytime.registry.PAItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(PinboardAnytime.MODID)
public class PinboardAnytime {
    public static final String MODID = "pinboard_anytime";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PINBOARD_TAB =
            CREATIVE_MODE_TABS.register("tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.pinboard_anytime"))
                    .withTabsBefore(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                    .icon(() -> PAItems.PINBOARD_ITEM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(PAItems.PINBOARD_ITEM.get());
                        output.accept(PAItems.ENDER_PINBOARD_ITEM.get());
                    })
                    .build());

    public PinboardAnytime(IEventBus modEventBus, ModContainer modContainer) {
        PABlocks.BLOCKS.register(modEventBus);
        PAItems.ITEMS.register(modEventBus);
        PABlockEntities.BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        // SERVER type so config (caps, delete permission) is synced to clients on join,
        // keeping the editor's predicted limits/permissions in step with the server.
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
    }
}
