package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: tell the player to open the pinboard editor at this position. */
public record OpenPinboardScreenPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenPinboardScreenPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "open_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPinboardScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, OpenPinboardScreenPayload::pos,
                    OpenPinboardScreenPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
