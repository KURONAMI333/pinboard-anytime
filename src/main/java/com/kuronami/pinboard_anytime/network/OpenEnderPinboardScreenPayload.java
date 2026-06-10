package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.Note;
import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Server -> client: open the ender (shared) pinboard screen with this initial notes list. */
public record OpenEnderPinboardScreenPayload(List<Note> notes) implements CustomPacketPayload {
    public static final Type<OpenEnderPinboardScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "open_ender_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenEnderPinboardScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    Note.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenEnderPinboardScreenPayload::notes,
                    OpenEnderPinboardScreenPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
