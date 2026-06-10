package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.Note;
import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Server -> client: refresh the ender pinboard's cached note list. Sent after mutations. */
public record SyncEnderNotesPayload(List<Note> notes) implements CustomPacketPayload {
    public static final Type<SyncEnderNotesPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "sync_ender_notes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncEnderNotesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    Note.STREAM_CODEC.apply(ByteBufCodecs.list()), SyncEnderNotesPayload::notes,
                    SyncEnderNotesPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
