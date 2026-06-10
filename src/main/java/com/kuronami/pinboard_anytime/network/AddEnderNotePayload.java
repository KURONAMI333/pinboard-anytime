package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: add a note to the server-wide ender pinboard pool. */
public record AddEnderNotePayload(String title, String body, boolean attachLocation)
        implements CustomPacketPayload {
    public static final Type<AddEnderNotePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "add_ender_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AddEnderNotePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, AddEnderNotePayload::title,
                    ByteBufCodecs.STRING_UTF8, AddEnderNotePayload::body,
                    ByteBufCodecs.BOOL, AddEnderNotePayload::attachLocation,
                    AddEnderNotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
