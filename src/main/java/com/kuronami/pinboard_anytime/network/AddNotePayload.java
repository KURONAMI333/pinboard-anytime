package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: add a note to the pinboard at {@code pos}. */
public record AddNotePayload(BlockPos pos, String title, String body, boolean attachLocation)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AddNotePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "add_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AddNotePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, AddNotePayload::pos,
                    ByteBufCodecs.STRING_UTF8, AddNotePayload::title,
                    ByteBufCodecs.STRING_UTF8, AddNotePayload::body,
                    ByteBufCodecs.BOOL, AddNotePayload::attachLocation,
                    AddNotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
