package com.kuronami.pinboard_anytime.registry;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import com.kuronami.pinboard_anytime.block.EnderPinboardBlock;
import com.kuronami.pinboard_anytime.block.PinboardBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PABlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(PinboardAnytime.MODID);

    public static final DeferredBlock<PinboardBlock> PINBOARD = BLOCKS.register(
            "pinboard",
            () -> new PinboardBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5F, 1.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion())
    );

    /**
     * Server-shared variant. Wood-board hardness like its regular sibling — the "ender"
     * isn't structural reinforcement, it's the ender-pearl essence that lets every copy
     * share the same notes pool across the server.
     */
    public static final DeferredBlock<EnderPinboardBlock> ENDER_PINBOARD = BLOCKS.register(
            "ender_pinboard",
            () -> new EnderPinboardBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5F, 1.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion())
    );

    private PABlocks() {}
}
