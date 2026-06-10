package com.kuronami.pinboard_anytime.registry;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import com.kuronami.pinboard_anytime.block.PinboardBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PABlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PinboardAnytime.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PinboardBlockEntity>> PINBOARD =
            BLOCK_ENTITIES.register("pinboard", () -> BlockEntityType.Builder.of(
                    PinboardBlockEntity::new, PABlocks.PINBOARD.get()
            ).build(null));

    private PABlockEntities() {}
}
