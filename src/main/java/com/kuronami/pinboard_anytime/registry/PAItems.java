package com.kuronami.pinboard_anytime.registry;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PAItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(PinboardAnytime.MODID);

    public static final DeferredItem<BlockItem> PINBOARD_ITEM =
            ITEMS.registerSimpleBlockItem("pinboard", PABlocks.PINBOARD);

    public static final DeferredItem<BlockItem> ENDER_PINBOARD_ITEM =
            ITEMS.registerSimpleBlockItem("ender_pinboard", PABlocks.ENDER_PINBOARD);

    private PAItems() {}
}
